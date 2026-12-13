"""Run save failure and real multi-process regression tests with isolated profiles."""
from pathlib import Path
import argparse, json, os, subprocess, time

root = Path(__file__).parent.resolve()
parser = argparse.ArgumentParser()
parser.add_argument('--jar', type=Path, default=root/'target/filius-dark.jar')
parser.add_argument('--name', default='fixed')
args = parser.parse_args()
output = root/'target/save-qa'/args.name
output.mkdir(parents=True, exist_ok=False)
java = Path(os.environ.get('ProgramFiles', 'C:/Program Files'))/'Filius/java-runtime/bin/java.exe'
cp = ';'.join(map(str, [root/'target/test-classes', args.jar.resolve(), java.parents[2], java.parents[2]/'lib/*']))
results = []

def command(home, *extra):
    return [str(java), '-Duser.home='+str(home), '-cp', cp, 'SaveSafetyTest', *extra]

home = output/'safety'
home.mkdir()
result = subprocess.run(command(home), cwd=root, capture_output=True, timeout=60, creationflags=subprocess.CREATE_NO_WINDOW)
(output/'safety.log').write_bytes(result.stdout+result.stderr)
results.append(dict(name='failure-preservation-and-conflict', status='PASS' if result.returncode==0 else 'FAIL'))

shared = output/'shared-home'
shared.mkdir()
processes = []
try:
    for label in ('A','B'):
        log = (output/(label+'.log')).open('wb')
        process = subprocess.Popen(command(shared,'session',label), cwd=root, stdout=log, stderr=subprocess.STDOUT, creationflags=subprocess.CREATE_NO_WINDOW)
        processes.append((label,process,log))
        deadline = time.monotonic()+20
        while not (shared/('ready-'+label)).exists():
            if process.poll() is not None or time.monotonic()>deadline:
                raise RuntimeError('Session did not become ready: '+label)
            time.sleep(.025)
    (shared/'check').write_text('go')
    for label, process, log in processes:
        code = process.wait(timeout=30)
        results.append(dict(name='simultaneous-session-'+label,status='PASS' if code==0 else 'FAIL'))
finally:
    for label, process, log in processes:
        if process.poll() is None:
            process.kill(); process.wait()
        log.close()

(output/'results.json').write_text(json.dumps(results,indent=2),encoding='utf-8')
print(json.dumps(results,indent=2))
raise SystemExit(0 if all(case['status']=='PASS' for case in results) else 1)
