#!/usr/bin/env python3
"""Check all twelve Christmas bread models against the runtime height fields."""
import json
import re
import struct
from pathlib import Path

root = Path(__file__).resolve().parents[2] / "src/main"
assets = root / "resources/assets/italiansdelight"
java = (root / "java/dev/italiansdelight/common/block/ChristmasBreadBlock.java").read_text()
dirs = {"north":(0,0,-1),"south":(0,0,1),"west":(-1,0,0),"east":(1,0,0),"up":(0,1,0),"down":(0,-1,0)}
for name in ("panettone", "pandoro", "ciambellone"):
    raw = re.search(r"int\[\]\[\] " + name.upper() + r" = (\{.*?\n    \});", java, re.S).group(1)
    heights = json.loads(raw.replace("{","[").replace("}","]"))
    assert len(heights) == 16 and all(len(row) == 16 for row in heights)
    whole = {(x,y,z) for z,row in enumerate(heights) for x,h in enumerate(row) for y in range(h)}
    for stage in range(4):
        def keep(x,z):
            q = (2 if z>=8 else 0)+(1 if x>=8 else 0)
            return stage==0 or stage==1 and q!=3 or stage==2 and q<2 or stage==3 and q==1
        voxels = {(x,y,z) for x,y,z in whole if keep(x,z)}
        expected = {(f,x,y,z) for x,y,z in voxels for f,(dx,dy,dz) in dirs.items() if (x+dx,y+dy,z+dz) not in voxels}
        model = json.loads((assets/"models/block"/(name+(f"_slice{stage}" if stage else "")+".json")).read_text())
        actual = set()
        for e in model["elements"]:
            lo,hi=e["from"],e["to"]
            assert all(isinstance(v,int) and 0<=v<=16 for v in lo+hi)
            assert all(a<b for a,b in zip(lo,hi))
            for f,face in e["faces"].items():
                uv=face["uv"]
                assert all(isinstance(v,int) and 0<=v<=16 for v in uv)
                dx,dy,dz=dirs[f]
                axis=next(i for i,v in enumerate((dx,dy,dz)) if v)
                dim=[hi[i]-lo[i] for i in range(3)]
                w,h=(dim[0],dim[2]) if axis==1 else (dim[0],dim[1]) if axis==2 else (dim[2],dim[1])
                assert (abs(uv[2]-uv[0]),abs(uv[3]-uv[1]))==(w,h), (name,stage,f,uv,dim)
                tex=model["textures"][face["texture"][1:]].split(":",1)[1]
                b=(assets/"textures"/(tex+".png")).read_bytes()
                assert struct.unpack(">II",b[16:24])==(16,16)
                for x in range(lo[0],hi[0]):
                    for y in range(lo[1],hi[1]):
                        for z in range(lo[2],hi[2]):
                            pos=(x,y,z)
                            if pos[axis] != (hi[axis]-1 if (dx,dy,dz)[axis]>0 else lo[axis]): continue
                            key=(f,x,y,z)
                            assert key not in actual
                            actual.add(key)
                            assert (face["texture"]=="#crumb") == ((x+dx,y+dy,z+dz) in whole)
        assert actual==expected, (name,stage,len(actual),len(expected))
        print(name, stage, "pixel-perfect UVs and exterior coverage OK")
