from pathlib import Path
from concurrent.futures import ThreadPoolExecutor,as_completed
import subprocess,os,shutil,json
root=Path(__file__).parent.resolve();output=root/'target/full-qa/services';output.mkdir(parents=True,exist_ok=True)
cp=';'.join(map(str,[root/'target/filius-dark.jar',root/'target/test-classes',Path('C:/Program Files/Filius'),Path('C:/Program Files/Filius/lib/*')]))
def run(case):
    group,entry=case
    home=output/(group+'-home');(home/'.filius').mkdir(parents=True,exist_ok=True)
    shutil.copyfile(Path(os.environ['USERPROFILE'])/'.filius/konfig.xml',home/'.filius/konfig.xml')
    cmd=['C:/Program Files/Filius/java-runtime/bin/java.exe','-Duser.home='+str(home),'-cp',cp,entry,group]
    try:
        result=subprocess.run(cmd,cwd=root,capture_output=True,timeout=60,creationflags=subprocess.CREATE_NO_WINDOW)
        log=(result.stdout+result.stderr).decode('utf-8',errors='replace');marker=('PASS ADVANCED ' if entry=='AdvancedFunctionsTest' else 'PASS SERVICE ')+group
        status='PASS' if result.returncode==0 and marker in log else 'FAIL'
    except subprocess.TimeoutExpired as e:log=((e.stdout or b'')+(e.stderr or b'')).decode('utf-8',errors='replace');status='TIMEOUT'
    (output/(group+'.log')).write_text(log,encoding='utf-8');return dict(group=group,status=status)
results=[]
with ThreadPoolExecutor(max_workers=2) as pool:
    cases=[(g,'ServiceEndToEndTest') for g in ['mail','echo','dhcp','p2p','firewall','files']]+[(g,'AdvancedFunctionsTest') for g in ['terminal','nat','wizard','image']]
    for future in as_completed([pool.submit(run,g) for g in cases]):
        row=future.result();results.append(row);print(row['status'],row['group'],flush=True)
(output/'results.json').write_text(json.dumps(results,indent=2),encoding='utf-8')
raise SystemExit(0 if all(r['status']=='PASS' for r in results) else 1)
