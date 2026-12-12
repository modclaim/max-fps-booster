#!/usr/bin/env python3
"""Fail closed if a release JAR has wrong-loader metadata or missing runtime classes."""
import hashlib
import json
from pathlib import Path
import sys
import tomllib
import zipfile

loader = sys.argv[1]
assert loader in ("fabric", "forge", "neoforge")
root = Path(__file__).resolve().parents[1]
props = dict(line.split("=", 1) for line in (root / "gradle.properties").read_text().splitlines()
             if "=" in line and not line.startswith("#"))
version = props["mod_version"]
base = root if loader == "fabric" else root / "platforms" / loader
jar = base / "build/libs" / f"max-fps-booster-26.4-{loader}-{version}.jar"
with zipfile.ZipFile(jar) as archive:
    names = set(archive.namelist())
    assert not any("/smoke/" in n or "smoke.mixins" in n for n in names), "CI harness leaked into release"
    metadata = {"fabric": "fabric.mod.json", "forge": "META-INF/mods.toml",
                "neoforge": "META-INF/neoforge.mods.toml"}
    assert metadata[loader] in names
    assert all(path not in names for key, path in metadata.items() if key != loader)
    assert "LICENSE" in names
    assert "assets/max-fps-booster/icon.png" in names
    mixins = json.loads(archive.read("max-fps-booster.mixins.json"))
    assert mixins["compatibilityLevel"] == ("JAVA_21" if loader == "forge" else "JAVA_25")
    assert mixins["required"] and mixins["injectors"]["defaultRequire"] == 1
    assert len(mixins["client"]) == 6
    for name in mixins["client"]:
        assert mixins["package"].replace(".", "/") + "/" + name + ".class" in names
    if loader == "fabric":
        data = json.loads(archive.read(metadata[loader]))
        assert data["version"] == version
        assert data["environment"] == "client"
        assert data["depends"]["minecraft"] == "=26.4"
    else:
        data = tomllib.loads(archive.read(metadata[loader]).decode())
        assert data["mods"][0]["version"] == version
        assert data["mods"][0]["modId"] == "max_fps_booster"
        if loader == "forge":
            assert data["clientSideOnly"]
            assert "MixinConfigs: max-fps-booster.mixins.json" in archive.read("META-INF/MANIFEST.MF").decode()
        else:
            assert data["mods"][0]["iconFile"] == "assets/max-fps-booster/icon.png"
            assert "logoFile" not in data["mods"][0]
            assert data["mixins"][0]["config"] == "max-fps-booster.mixins.json"
        for name in names:
            if name.endswith(".class"):
                assert b"net/fabricmc/" not in archive.read(name), name + " depends on Fabric"
    for name in names:
        if name.endswith(".class"):
            assert int.from_bytes(archive.read(name)[6:8], "big") == (65 if loader == "forge" else 69), name + " has wrong Java target"
print(f"OK {jar.name} SHA256 {hashlib.sha256(jar.read_bytes()).hexdigest()}")
