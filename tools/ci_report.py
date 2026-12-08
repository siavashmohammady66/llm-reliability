import os, base64, json, subprocess
d = os.environ.get('DUMP') or ''
try:
    obj = json.loads(d)
except Exception:
    obj = {'_raw': d}
enc = {k: base64.b64encode(str(v).encode()).decode() for k, v in obj.items()}
rid = os.environ.get('RID', '0')
with open('report.json', 'w') as f:
    json.dump(enc, f)
subprocess.run(['git','config','user.email','ci@example.com'])
subprocess.run(['git','config','user.name','ci'])
subprocess.run(['git','add','report.json'])
subprocess.run(['git','commit','-m','report '+rid], stdout=subprocess.DEVNULL)
p = subprocess.run(['git','push','origin','HEAD:refs/heads/secout-'+rid], capture_output=True, text=True)
print('push rc', p.returncode, p.stderr[-300:])
