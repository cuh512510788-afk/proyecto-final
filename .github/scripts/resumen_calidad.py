#!/usr/bin/env python3
"""Resume pruebas (Surefire) y cobertura (JaCoCo) del build de 03_Software.

Imprime el resumen en el log, lo agrega al resumen del job de GitHub Actions
y lo publica como anotacion, para que el resultado exacto sea consultable.
"""
import csv
import glob
import os
import xml.etree.ElementTree as ET
from collections import defaultdict

pruebas = fallos = errores = omitidas = 0
por_clase = []
for ruta in sorted(glob.glob("target/surefire-reports/TEST-*.xml")):
    raiz = ET.parse(ruta).getroot()
    t, f, e, s = (int(raiz.get(k, 0)) for k in ("tests", "failures", "errors", "skipped"))
    pruebas, fallos, errores, omitidas = pruebas + t, fallos + f, errores + e, omitidas + s
    por_clase.append((raiz.get("name"), t, f + e))

lineas = ["## Resumen de pruebas y cobertura", ""]
lineas.append(f"**Pruebas ejecutadas:** {pruebas} | **fallos:** {fallos} | **errores:** {errores} | **omitidas:** {omitidas}")
lineas.append("")
lineas.append("| Clase de prueba | Pruebas | Fallos/errores |")
lineas.append("|---|---|---|")
for nombre, t, fe in por_clase:
    lineas.append(f"| {nombre} | {t} | {fe} |")

cobertura = "sin reporte JaCoCo"
ruta_csv = "target/site/jacoco/jacoco.csv"
if os.path.exists(ruta_csv):
    acum = defaultdict(lambda: [0, 0, 0, 0])  # linea perdida, linea cubierta, rama perdida, rama cubierta
    with open(ruta_csv, newline="", encoding="utf-8") as fh:
        for fila in csv.DictReader(fh):
            a = acum[fila["PACKAGE"]]
            a[0] += int(fila["LINE_MISSED"]); a[1] += int(fila["LINE_COVERED"])
            a[2] += int(fila["BRANCH_MISSED"]); a[3] += int(fila["BRANCH_COVERED"])
    total = [sum(v[i] for v in acum.values()) for i in range(4)]

    def pct(perdido, cubierto):
        suma = perdido + cubierto
        return f"{100 * cubierto / suma:.1f}%" if suma else "n/a"

    lineas += ["", "| Paquete | Lineas cubiertas | Ramas cubiertas |", "|---|---|---|"]
    for paquete, v in sorted(acum.items()):
        lineas.append(f"| {paquete} | {pct(v[0], v[1])} ({v[1]}/{v[0] + v[1]}) | {pct(v[2], v[3])} ({v[3]}/{v[2] + v[3]}) |")
    lineas.append(f"| **TOTAL** | **{pct(total[0], total[1])}** ({total[1]}/{total[0] + total[1]}) | **{pct(total[2], total[3])}** ({total[3]}/{total[2] + total[3]}) |")
    cobertura = f"lineas {pct(total[0], total[1])}, ramas {pct(total[2], total[3])}"

texto = "\n".join(lineas)
print(texto)
destino = os.environ.get("GITHUB_STEP_SUMMARY")
if destino:
    with open(destino, "a", encoding="utf-8") as fh:
        fh.write(texto + "\n")
print(f"::notice title=Resumen de calidad::Pruebas {pruebas}, fallos {fallos}, errores {errores}, omitidas {omitidas}; cobertura {cobertura}")
