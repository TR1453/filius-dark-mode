from pathlib import Path
from concurrent.futures import ThreadPoolExecutor, as_completed
import subprocess, json, re, time

root = Path(__file__).parent.resolve()
output = root / 'target/full-qa/upstream'
output.mkdir(parents=True, exist_ok=True)
cp = ';'.join(map(str, [root/'target/classes', root/'target/upstream-test-classes', root/'src/test/resources', root/'target/test-libs/*', Path('C:/Program Files/Filius/filius.jar'), Path('C:/Program Files/Filius'), Path('C:/Program Files/Filius/lib/*')]))
classes = ['.'.join(p.relative_to(root/'src/test/java').with_suffix('').parts) for p in (root/'src/test/java').rglob('*Test.java')]
def run(name):
    home = output/name
    home.mkdir(exist_ok=True)
    command = ['C:/Program Files/Filius/java-runtime/bin/java.exe', '-Dnet.bytebuddy.experimental=true', '-Duser.home='+str(home), '-cp', cp, 'org.junit.runner.JUnitCore', name]
    start = time.monotonic()
    try:
        result = subprocess.run(command, cwd=root, capture_output=True, timeout=60, creationflags=subprocess.CREATE_NO_WINDOW)
        log = (result.stdout+result.stderr).decode('utf-8', errors='replace')
        status = 'PASS' if result.returncode == 0 else 'FAIL'
    except subprocess.TimeoutExpired as e:
        status, log = 'TIMEOUT', ((e.stdout or b'')+(e.stderr or b'')).decode('utf-8', errors='replace')
    (output/(name+'.log')).write_text(log, encoding='utf-8')
    count = re.search(r'OK \((\d+) tests?\)|Tests run: (\d+)',log)
    return dict(name=name,status=status,tests=int(next(x for x in count.groups() if x)) if count else 0,seconds=round(time.monotonic()-start,2))
results=[]
with ThreadPoolExecutor(max_workers=3) as executor:
    for future in as_completed([executor.submit(run,n) for n in classes]):
        result=future.result(); results.append(result)
        print(result['status'],result['name'],result['tests'],flush=True)
(output/'results.json').write_text(json.dumps(results,indent=2),encoding='utf-8')
print('SUMMARY',json.dumps({'classes':len(results),'tests':sum(r['tests'] for r in results),'failed':[r['name'] for r in results if r['status']!='PASS']}),flush=True)
