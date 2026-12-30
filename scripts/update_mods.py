#!/usr/bin/env python3
"""Regenerate mods/catalog.json with 200 real mods from Modrinth API.
Daily GitHub Action runs this: catalog refreshes every day with 200 mods
(most downloaded + newest updated rotation), each installable in-launcher."""
import json, urllib.request, urllib.parse, datetime, os
API="https://api.modrinth.com/v2/search"
def fetch(index, limit=100, offset=0):
    q=urllib.parse.urlencode({"limit":limit,"offset":offset,"index":index,
      "facets":json.dumps([["project_type:mod"]])})
    req=urllib.request.Request(f"{API}?{q}",headers={"User-Agent":"X-Launcher/1.0 (github.com/amirhazbavi14/x-launcher)"})
    return json.load(urllib.request.urlopen(req,timeout=30))["hits"]
def main():
    seen={}
    for index in ("downloads","updated"):
        for off in (0,100):
            for h in fetch(index,100,off):
                if h["project_id"] in seen: continue
                seen[h["project_id"]]={
                  "id":h["project_id"],"slug":h["slug"],"title":h["title"],
                  "description":h.get("description",""),"author":h.get("author",""),
                  "icon":h.get("icon_url") or "","downloads":h.get("downloads",0),
                  "categories":h.get("display_categories",[]),
                  "loaders":[c for c in h.get("categories",[]) if c in ("fabric","forge","neoforge","quilt")],
                  "gameVersions":h.get("versions",[])[-12:],
                  "modrinth":"https://modrinth.com/mod/"+h["slug"]}
                if len(seen)>=200: break
            if len(seen)>=200: break
        if len(seen)>=200: break
    mods=sorted(seen.values(),key=lambda m:-m["downloads"])[:200]
    out={"generated":datetime.datetime.now(datetime.timezone.utc).isoformat(),
         "source":"Modrinth API","count":len(mods),"mods":mods}
    for p in ("mods/catalog.json","src/main/resources/mods/catalog.json"):
        os.makedirs(os.path.dirname(p) or ".",exist_ok=True)
        json.dump(out,open(p,"w",encoding="utf-8"),ensure_ascii=False,indent=1)
    print("catalog mods:",len(mods))
if __name__=="__main__": main()
