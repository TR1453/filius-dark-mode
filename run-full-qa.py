from pathlib import Path
import subprocess, json, shutil, os

root=Path(__file__).parent.resolve()
output=root/'target/full-qa/final'
output.mkdir(parents=True,exist_ok=True)
cp=';'.join(map(str,[root/'target/filius-dark.jar',root/'target/test-classes',Path('C:/Program Files/Filius'),Path('C:/Program Files/Filius/lib/*')]))
cases=['ZoomTest','ZoomCableHitTest','ZoomRepaintTest','DocumentColorTest','ThemeSmokeTest','FullWorkflowTest','SidebarWorkflowTest','NetworkAndAppsTest','BrowserHttpTest','ExplorerOpenTest']
results=[]
for name in cases:
    home=output/(name+'-home')
    (home/'.filius').mkdir(parents=True,exist_ok=True)
    shutil.copyfile(Path(os.environ['USERPROFILE'])/'.filius/konfig.xml',home/'.filius/konfig.xml')
    # Each complete run starts with a known appearance, without touching the actual profile.
    (home/'.filius/appearance.txt').write_text('dark',encoding='utf-8')
    command=['C:/Program Files/Filius/java-runtime/bin/java.exe','-Duser.home='+str(home),'-cp',cp,name]
    if name=='ExplorerOpenTest':
        scenario=home/'Netzwerk mit Leerzeichen ä.fls'
        shutil.copyfile(root/'src/test/resources/einfaches_rechnernetz_komplett.fls',scenario)
        command.append(str(scenario))
    try:
        result=subprocess.run(command,cwd=root,capture_output=True,timeout=60,creationflags=subprocess.CREATE_NO_WINDOW)
        log=(result.stdout+result.stderr).decode('utf-8',errors='replace')
        status='PASS' if result.returncode==0 and 'PASS' in log else 'FAIL'
    except subprocess.TimeoutExpired as e:
        status='TIMEOUT';log=((e.stdout or b'')+(e.stderr or b'')).decode('utf-8',errors='replace')
    (output/(name+'.log')).write_text(log,encoding='utf-8')
    results.append(dict(name=name,status=status))
    print(status,name,flush=True)
    if name=='ThemeSmokeTest' and status=='PASS':
        restart=subprocess.run(command+['restart'],cwd=root,capture_output=True,timeout=15,creationflags=subprocess.CREATE_NO_WINDOW)
        status='PASS' if restart.returncode==0 else 'FAIL'
        (output/'ThemePreferenceRestart.log').write_bytes(restart.stdout+restart.stderr)
        results.append(dict(name='ThemePreferenceRestart',status=status));print(status,'ThemePreferenceRestart',flush=True)
(output/'results.json').write_text(json.dumps(results,indent=2),encoding='utf-8')
if any(r['status']!='PASS' for r in results): raise SystemExit(1)
print('PASS: all packaged-build functional and regression suites',flush=True)
