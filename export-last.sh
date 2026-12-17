#!/bin/bash
cd ~/Documenti/docker-app || exit 1
mkdir -p transcripts
ID=$(opencode session list --max-count 1 --format json | python3 -c "import sys,json; d=json.load(sys.stdin); print(d[0]['id'] if d else '')")
[ -z "$ID" ] && { echo "Nessuna sessione"; exit 1; }
timeout 30 opencode session export "$ID" | cat > "transcripts/$ID.json"
[ -s "transcripts/$ID.json" ] || { echo "Export vuoto per $ID"; exit 1; }
python3 - "$ID" <<'PY'
import json,sys
sid=sys.argv[1]
d=json.load(open(f"transcripts/{sid}.json"))
out=[f"# {d['info'].get('title',sid)}\n"]
for m in d['messages']:
    if m['type']=='user': out.append("\n## User\n"+m.get('text',''))
    elif m['type']=='synthetic': out.append("\n## Synthetic\n"+str(m.get('text','')))
    elif m['type']=='assistant':
        out.append("\n## Assistant")
        for c in m.get('content',[]):
            if c['type']=='text': out.append(c.get('text',''))
            elif c['type']=='tool':
                s=c.get('state',{})
                out.append(f"\n**Tool: {c.get('name')}** [{s.get('status')}]\n```json\n{json.dumps(s.get('input',{}),indent=2,ensure_ascii=False)}\n```\n{str(s.get('output') or s.get('error') or '')[:2000]}")
open(f"transcripts/{sid}.md",'w').write("\n".join(out))
print(f"transcripts/{sid}.md")
PY
