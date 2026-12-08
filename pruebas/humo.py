"""Pruebas de punta a punta por HTTP. Requiere la aplicación en marcha y datos recién cargados.

Sirve para las dos versiones: Jakarta (8080) y Spring Boot (http://localhost:8081/eventos).
Uso:  python pruebas/humo.py [URL_BASE]     (solo biblioteca estándar)
Modifica datos: vuelva a ejecutar schema.sql y data.sql antes de repetirlas.
"""
import datetime as dt
import http.cookiejar
import re
import sys
import urllib.error
import urllib.parse
import urllib.request
from concurrent.futures import ThreadPoolExecutor

BASE = sys.argv[1] if len(sys.argv) > 1 else "http://localhost:8080/eventos"
CLAVE = "Demo2026!"
resultados = []


class SinRedireccion(urllib.request.HTTPRedirectHandler):
    def redirect_request(self, *args):
        return None


class Cliente:
    def __init__(self):
        self.jar = http.cookiejar.CookieJar()
        self.http = urllib.request.build_opener(
            urllib.request.ProxyHandler({}), urllib.request.HTTPCookieProcessor(self.jar), SinRedireccion)

    def pedir(self, ruta, datos=None):
        cuerpo = urllib.parse.urlencode(datos).encode() if datos is not None else None
        try:
            r = self.http.open(BASE + ruta, cuerpo, timeout=20)
        except urllib.error.HTTPError as e:
            r = e
        return r.status if hasattr(r, "status") else r.code, r.headers, r.read().decode("utf-8-sig", "replace")

    def sesion(self):
        return next((c.value for c in self.jar if c.name == "JSESSIONID"), None)

    def token(self, ruta):
        return re.search(r'name="_csrf" value="([^"]+)"', self.pedir(ruta)[2]).group(1)

    def post(self, ruta, datos, formulario="/perfil"):
        datos = dict(datos, _csrf=self.token(formulario))
        estado, cabeceras, cuerpo = self.pedir(ruta, datos)
        if estado == 302:  # sigue el redireccionamiento para leer el mensaje
            destino = cabeceras["Location"].split("/eventos", 1)[1]
            return estado, self.pedir(destino)[2]
        return estado, cuerpo

    def entrar(self, correo, clave=CLAVE):
        token = self.token("/login")
        antes = self.sesion()
        estado = self.pedir("/login", {"correo": correo, "password": clave, "_csrf": token})[0]
        return estado, antes, self.sesion()


def comprobar(nombre, condicion):
    resultados.append((nombre, bool(condicion)))
    print(("PASA  " if condicion else "FALLA ") + nombre)


anonimo, admin, org, part = Cliente(), Cliente(), Cliente(), Cliente()
PROTEGIDAS = ["/eventos", "/perfil", "/inscripciones", "/gestion/eventos", "/gestion/participantes?evento=1",
              "/gestion/reportes", "/admin/panel", "/admin/usuarios"]
for ruta in PROTEGIDAS:
    estado, cab, _ = anonimo.pedir(ruta)
    comprobar(f"Anónimo redirigido a login en {ruta}", estado == 302 and cab["Location"].endswith("/login"))

estado, _, cuerpo = anonimo.pedir("/login", {"correo": "admin@demo.local", "password": CLAVE})
comprobar("POST sin token CSRF se rechaza (403)", estado == 403)
intruso = Cliente()
intruso.entrar("admin@demo.local", "incorrecta")
comprobar("Contraseña incorrecta no inicia sesión", intruso.pedir("/perfil")[0] == 302)

estado, antes, despues = admin.entrar("admin@demo.local")
comprobar("Administrador inicia sesión", estado == 302)
print(f"      G7: id de sesión antes={antes[:8]}… después={despues[:8]}… cambió={antes != despues}")
resultados_g7 = antes != despues
comprobar("Organizador inicia sesión", org.entrar("organizador@demo.local")[0] == 302)
comprobar("Participante inicia sesión", part.entrar("participante@demo.local")[0] == 302)

for ruta in ["/admin/panel", "/admin/usuarios", "/gestion/eventos", "/gestion/reportes"]:
    comprobar(f"Participante recibe 403 en {ruta}", part.pedir(ruta)[0] == 403)
comprobar("Organizador recibe 403 en /admin/usuarios", org.pedir("/admin/usuarios")[0] == 403)

for cliente, rutas in [(admin, ["/eventos", "/perfil", "/admin/panel", "/admin/usuarios", "/gestion/eventos",
                                "/gestion/eventos?nuevo", "/gestion/reportes", "/gestion/participantes?evento=1"]),
                       (part, ["/eventos", "/eventos?id=1", "/inscripciones"])]:
    for ruta in rutas:
        estado, _, cuerpo = cliente.pedir(ruta)
        comprobar(f"Vista {ruta} responde 200", estado == 200 and "</html>" in cuerpo)

cartelera = part.pedir("/eventos")[2]
comprobar("Acentos correctos en encabezado y pie",
          "Gestión de Eventos Académicos" in cartelera and "Ingeniería en Computación" in cartelera)
comprobar("Cartelera muestra publicados y oculta borradores",
          "Taller de Git" in cartelera and "en borrador" not in cartelera)
comprobar("Borrador no accesible por URL directa", "en borrador" not in part.pedir("/eventos?id=3")[2])
comprobar("Búsqueda filtra", "Taller de Git" not in part.pedir("/eventos?q=seguridad")[2])
comprobar("Intento de inyección SQL no devuelve datos",
          "No hay eventos" in part.pedir("/eventos?q=" + urllib.parse.quote("' OR '1'='1"))[2])
comprobar("Parámetro no numérico se maneja sin error 500", part.pedir("/eventos?id=abc")[0] == 302)

inicio = dt.datetime.now() + dt.timedelta(days=5)
evento = {"accion": "guardar", "id": "0", "titulo": "Prueba <script>alert(1)</script>", "descripcion": "Prueba",
          "ubicacion": "Aula", "categoria": "1", "cupo": "10", "inicio": inicio.strftime("%Y-%m-%dT%H:%M"),
          "fin": (inicio + dt.timedelta(hours=2)).strftime("%Y-%m-%dT%H:%M")}
estado, cuerpo = org.post("/gestion/eventos", evento)
comprobar("Organizador crea evento", "Evento guardado" in cuerpo)
comprobar("Texto del usuario se escapa (XSS)", "<script>alert" not in cuerpo and "&lt;script&gt;" in cuerpo)
nuevo = max(int(x) for x in re.findall(r"participantes\?evento=(\d+)", cuerpo))
_, cuerpo = org.post("/gestion/eventos", dict(evento, fin=evento["inicio"]))
comprobar("Rechaza fin que no es posterior al inicio", "posterior al inicio" in cuerpo)
_, cuerpo = org.post("/gestion/eventos", dict(evento, id=str(nuevo), titulo="Prueba editada"))
comprobar("Organizador edita su evento", "Prueba editada" in cuerpo)
_, cuerpo = org.post("/gestion/eventos", {"accion": "publicar", "id": str(nuevo)})
comprobar("Publica evento", "Evento publicado" in cuerpo)
_, cuerpo = org.post("/gestion/eventos", {"accion": "despublicar", "id": str(nuevo)})
comprobar("Despublica evento", "retirado" in cuerpo)
_, cuerpo = org.post("/gestion/eventos", {"accion": "eliminar", "id": str(nuevo)})
comprobar("Elimina evento sin inscripciones", "Evento eliminado" in cuerpo)

_, cuerpo = part.post("/inscripciones", {"evento": "2"})
comprobar("Participante se inscribe", "Inscripción confirmada" in cuerpo)
_, cuerpo = part.post("/inscripciones", {"evento": "2"})
comprobar("Impide inscripción duplicada", "Ya está inscrito" in cuerpo)
otros = []
for n in (1, 2):
    c = Cliente()
    c.post("/registro", {"nombre": "Prueba", "apellidos": str(n), "correo": f"p{n}@demo.local",
                         "password": CLAVE}, "/registro")
    comprobar(f"Registro y acceso de participante {n}", c.entrar(f"p{n}@demo.local")[0] == 302)
    otros.append(c)
_, cuerpo = otros[0].post("/inscripciones", {"evento": "2"})
comprobar("Ocupa el último lugar", "Inscripción confirmada" in cuerpo)
_, cuerpo = otros[1].post("/inscripciones", {"evento": "2"})
comprobar("Respeta el cupo máximo", "No quedan lugares" in cuerpo)
mia = re.search(r'name="id" value="(\d+)"', part.pedir("/inscripciones")[2]).group(1)
_, cuerpo = otros[1].post("/inscripciones", {"accion": "cancelar", "id": mia})
comprobar("No puede cancelar la inscripción de otra persona", "No puede cancelar" in cuerpo)
_, cuerpo = part.post("/inscripciones", {"accion": "cancelar", "id": mia})
comprobar("Cancela su inscripción", "Inscripción cancelada" in cuerpo)
_, cuerpo = otros[1].post("/inscripciones", {"evento": "2"})
comprobar("El lugar liberado se puede ocupar", "Inscripción confirmada" in cuerpo)
_, cuerpo = org.post("/gestion/eventos", {"accion": "eliminar", "id": "2"})
comprobar("No elimina evento con inscripciones", "cancélelo" in cuerpo)
_, cuerpo = org.post("/gestion/participantes", {"accion": "asistencia", "id": mia, "evento": "2"})
comprobar("No registra asistencia antes del inicio", "a partir del inicio" in cuerpo)
_, cuerpo = org.post("/gestion/participantes", {"accion": "asistencia", "id": "1", "evento": "4"})
comprobar("Impide asistencia duplicada", "ya estaba registrada" in cuerpo)

# Concurrencia: seis participantes compiten a la vez por un solo lugar.
_, cuerpo = org.post("/gestion/eventos", dict(evento, titulo="Un lugar", cupo="1"))
unico = max(int(x) for x in re.findall(r"participantes\?evento=(\d+)", cuerpo))
org.post("/gestion/eventos", {"accion": "publicar", "id": str(unico)})
rivales = []
for n in range(10, 16):
    c = Cliente()
    c.post("/registro", {"nombre": "Rival", "apellidos": str(n), "correo": f"r{n}@demo.local",
                         "password": CLAVE}, "/registro")
    c.entrar(f"r{n}@demo.local")
    rivales.append(c)
with ThreadPoolExecutor(6) as grupo:
    respuestas = list(grupo.map(lambda c: c.post("/inscripciones", {"evento": str(unico)})[1], rivales))
comprobar("Concurrencia: solo una de 6 inscripciones simultáneas obtiene el lugar",
          sum("Inscripción confirmada" in r for r in respuestas) == 1)

estado, cab, csv = org.pedir("/gestion/reportes?tipo=asistencia&evento=4&formato=csv")
comprobar("Exporta CSV de asistencia", estado == 200 and "text/csv" in cab["Content-Type"] and '"Sí"' in csv)
for tipo in ["eventos", "participantes", "inscripciones", "asistencia"]:
    comprobar(f"Reporte {tipo} responde 200", admin.pedir(f"/gestion/reportes?tipo={tipo}")[0] == 200)

_, cuerpo = admin.post("/admin/usuarios", {"accion": "crear", "nombre": "Otro", "apellidos": "Organizador",
                       "correo": "org2@demo.local", "password": CLAVE, "rol": "ORGANIZADOR"})
comprobar("Administrador crea cuenta", "Cuenta creada" in cuerpo)
org2 = Cliente()
org2.entrar("org2@demo.local")
_, cuerpo = org2.post("/gestion/eventos", {"accion": "cancelar", "id": "1"})
comprobar("Organizador no modifica eventos ajenos", "sus propios eventos" in cuerpo)
_, cuerpo = part.post("/perfil", {"actual": CLAVE, "nueva": "OtraClave2026"})
comprobar("Cambia contraseña", "Contraseña actualizada" in cuerpo)
comprobar("Entra con la contraseña nueva", Cliente().entrar("participante@demo.local", "OtraClave2026")[0] == 302)
lista = admin.pedir("/admin/usuarios")[2]
fila = lista[lista.index("org2@demo.local"):]
id_org2 = re.search(r'name="id" value="(\d+)"', fila).group(1)
admin.post("/admin/usuarios", {"id": id_org2, "rol": "ORGANIZADOR"})
comprobar("Una cuenta desactivada pierde el acceso de inmediato", org2.pedir("/gestion/eventos")[0] == 302)
part.post("/logout", {})
comprobar("Cerrar sesión invalida el acceso", part.pedir("/inscripciones")[0] == 302)
comprobar("G7: el identificador de sesión cambia al iniciar sesión", resultados_g7)

fallas = [n for n, ok in resultados if not ok]
print(f"\nTotal {len(resultados)}  pasan {len(resultados) - len(fallas)}  fallan {len(fallas)}")
sys.exit(1 if fallas else 0)
