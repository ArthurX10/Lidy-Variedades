#!/usr/bin/env python3
"""
Script para gerar instalador Windows (.exe) usando jpackage.
Configurável via variáveis de ambiente.
"""
import os
import sys
import shutil
import subprocess

# ============================================================
# CONFIGURAÇÕES - podem ser sobrescritas por variáveis de ambiente
# ============================================================
# JAVA_HOME: caminho para o JDK 21+ (LTS)
JAVA_HOME = os.environ.get("JAVA_HOME") or r"C:\Program Files\Java\jdk-21"

# WIX_DIR: opcional - WiX 4.x (jpackage >= JDK 16 usa nativo, WiX só para .msi legacy)
WIX_DIR = os.environ.get("WIX_DIR") or r"C:\wix4"

# Diretórios base (relativos ao script)
BASE_DIR = os.path.dirname(os.path.abspath(__file__))
DESKTOP_TARGET = os.path.join(BASE_DIR, "desktop", "target")
BACKEND_JAR = os.path.join(BASE_DIR, "backend", "target", "LidyVariedades-0.0.1-SNAPSHOT.jar")

# Diretórios de trabalho
INPUT_DIR = os.path.join(BASE_DIR, "package_input")
OUTPUT_DIR = os.path.join(BASE_DIR, "Instalador_LidyVariedades")

# ============================================================
# VALIDAÇÕES
# ============================================================
def find_jpackage():
    """Encontra o executável jpackage."""
    java_home = JAVA_HOME
    if not java_home:
        # Tenta detectar do PATH
        java_exe = shutil.which("java")
        if java_exe:
            java_home = os.path.dirname(os.path.dirname(java_exe))
    
    if not java_home or not os.path.isdir(java_home):
        print(f"[ERRO] JAVA_HOME não encontrado: {java_home}")
        print("       Defina JAVA_HOME apontando para JDK 21+")
        return None
    
    jpackage = os.path.join(java_home, "bin", "jpackage.exe")
    if not os.path.isfile(jpackage):
        print(f"[ERRO] jpackage não encontrado em: {jpackage}")
        print("       Use JDK 16+ (jpackage incluído)")
        return None
    
    return jpackage

def find_wix():
    """Encontra WiX (opcional - só para .msi legacy)."""
    wix_candle = os.path.join(WIX_DIR, "candle.exe")
    if os.path.isfile(wix_candle):
        return WIX_DIR
    # Tenta WiX no PATH
    wix_candle = shutil.which("candle.exe")
    if wix_candle:
        return os.path.dirname(wix_candle)
    return None

def main():
    jpackage_exe = find_jpackage()
    if not jpackage_exe:
        sys.exit(1)
    
    wix_dir = find_wix()
    
    print("============================================================")
    print("       GERANDO INSTALADOR WINDOWS (.exe)")
    print("             LIDY VARIEDADES")
    print("============================================================")
    print(f"JAVA_HOME: {JAVA_HOME}")
    print(f"jpackage:  {jpackage_exe}")
    print(f"WiX:       {wix_dir or 'não encontrado (opcional)'}")
    print(f"Base dir:  {BASE_DIR}")
    print()

    # Limpa diretórios de trabalho
    for d in (INPUT_DIR, OUTPUT_DIR):
        if os.path.exists(d):
            shutil.rmtree(d)
        os.makedirs(d, exist_ok=True)

    print("1. Copiando arquivos para o diretório de empacotamento...")
    
    # Desktop JAR
    desktop_jar = os.path.join(DESKTOP_TARGET, "LidyVariedades-Desktop-1.0-SNAPSHOT.jar")
    if not os.path.isfile(desktop_jar):
        print(f"[ERRO] Desktop JAR não encontrado: {desktop_jar}")
        sys.exit(1)
    shutil.copy(desktop_jar, os.path.join(INPUT_DIR, "LidyVariedades-Desktop.jar"))
    
    # Dependências (lib/)
    lib_dir = os.path.join(DESKTOP_TARGET, "dependency")
    if os.path.isdir(lib_dir):
        for f in os.listdir(lib_dir):
            if f.endswith(".jar"):
                shutil.copy(os.path.join(lib_dir, f), os.path.join(INPUT_DIR, f))
    
    # Backend JAR
    if not os.path.isfile(BACKEND_JAR):
        print(f"[ERRO] Backend JAR não encontrado: {BACKEND_JAR}")
        sys.exit(1)
    shutil.copy(BACKEND_JAR, os.path.join(INPUT_DIR, "backend.jar"))
    
    print(f"   Arquivos prontos no input_dir: {len(os.listdir(INPUT_DIR))}")

    print("2. Gerando o instalador Windows com jpackage...")
    
    # Prepara ambiente
    env = os.environ.copy()
    path_parts = [JAVA_HOME + r"\bin"] if JAVA_HOME else []
    if wix_dir:
        path_parts.append(wix_dir)
    path_parts.append(env.get("PATH", ""))
    env["PATH"] = ";".join(path_parts)

    cmd = [
        jpackage_exe,
        "--type", "exe",
        "--name", "LidyVariedades",
        "--app-version", "1.0",
        "--vendor", "Lidy Variedades",
        "--description", "Sistema de Gestão e Estoque - Lidy Variedades",
        "--input", INPUT_DIR,
        "--main-jar", "LidyVariedades-Desktop.jar",
        "--main-class", "org.example.lidyvariedadesdesktop.Launcher",
        "--win-shortcut",
        "--win-menu",
        "--win-dir-chooser",
        "--dest", OUTPUT_DIR
    ]

    print(f"   Comando: {' '.join(cmd)}")
    
    result = subprocess.run(cmd, env=env, capture_output=True, text=True)

    if result.returncode == 0:
        print("\nSUCESSO TOTAL! Instalador gerado em:")
        for f in os.listdir(OUTPUT_DIR):
            print(f"  - {os.path.join(OUTPUT_DIR, f)}")
    else:
        print("\nFalha ao gerar o instalador.")
        print("STDOUT:\n", result.stdout)
        print("STDERR:\n", result.stderr)
        sys.exit(1)

if __name__ == "__main__":
    main()