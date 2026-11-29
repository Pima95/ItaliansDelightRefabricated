"""Start a real installed 1.20.1 server with the release-candidate JAR, not userdev."""
import pathlib
import re
import subprocess
import sys

ready = False
initialized = False
errors = []
bad_resource = re.compile(
    r"Parsing error loading (?:custom advancement|recipe) italiansdelight:"
    r"|Couldn't (?:read|load) tag.*italiansdelight"
    r"|Couldn't (?:parse|load) loot table italiansdelight:"
    r"|Couldn't parse element loot_tables:italiansdelight:"
)
with pathlib.Path("server-console.log").open("w", encoding="utf-8") as log:
    process = subprocess.Popen(
        ["bash", "run.sh", "nogui"], stdin=subprocess.PIPE, stdout=subprocess.PIPE,
        stderr=subprocess.STDOUT, text=True, encoding="utf-8", errors="replace", bufsize=1
    )
    try:
        for line in process.stdout:
            print(line, end="", flush=True)
            log.write(line)
            log.flush()
            if "Pronta! Buon appetito." in line:
                initialized = True
            if bad_resource.search(line):
                errors.append(line.strip())
            if not ready and re.search(r'Done \([0-9.]+s\)! For help', line):
                ready = True
                process.stdin.write("stop\n")
                process.stdin.flush()
        result = process.wait()
    finally:
        if process.poll() is None:
            process.kill()
            process.wait()
if result or not initialized or not ready or errors:
    sys.exit(f"Packaged server smoke failed: exit={result}, IDR={initialized}, ready={ready}, resource_errors={errors}")
print("IDR_PACKAGED_SERVER_PASS")
