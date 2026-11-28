import numpy as np, os, collections, sys
S="/tmp/claude-0/-home-claude/f360dc45-4134-5784-9221-f3f5b66e9ae3/scratchpad"
B=S+"/bake76"
cache={}
def col(x,z):
    rx,rz=x>>9,z>>9
    if (rx,rz) not in cache:
        p=os.path.join(B,"%d.%d.npz"%(rx,rz)); cache[(rx,rz)]=np.load(p) if os.path.exists(p) else None
    d=cache[(rx,rz)]
    return str(d["names"][d["id"][z-rz*512,x-rx*512]]).replace("minecraft:","").split("[")[0], int(d["y"][z-rz*512,x-rx*512])
FOUNT=("stone_brick","quartz","diorite","calcite","water","seagrass","lily_pad","kelp","dripleaf","sandstone","polished_andesite","smooth_stone","andesite","prismarine","end_rod","lantern","stone_button")
def grow(x0,z0,x1,z1,name):
    seeds=[(x,z) for x in range(x0,x1+1) for z in range(z0,z1+1) if "water" in col(x,z)[0]]
    gy=min(col(x,z)[1] for x,z in seeds)
    seen=set(seeds); st=list(seeds)
    while st:
        x,z=st.pop()
        for dx,dz in ((1,0),(-1,0),(0,1),(0,-1)):
            nx,nz=x+dx,z+dz
            if (nx,nz) in seen: continue
            n,y=col(nx,nz)
            if any(k in n for k in FOUNT) and abs(nx-x0)<14 and abs(nz-z0)<14:
                seen.add((nx,nz)); st.append((nx,nz))
    xs=[a for a,b in seen]; zs=[b for a,b in seen]
    around=[col(x,z)[1] for x in range(min(xs)-2,max(xs)+3) for z in (min(zs)-2,max(zs)+2)]
    print(name, (min(xs),min(zs),max(xs),max(zs)), "water y",gy, "rim max", max(col(x,z)[1] for x,z in seen), "ground", int(np.median(around)), len(seen))
for a in [(-2203,701,-2197,707,"goldenrod_w"),(-2188,701,-2182,707,"goldenrod_e"),(-2126,477,-2117,486,"national_park"),(-544,422,-538,428,"celadon"),(-512,427,-509,430,"celadon_q1"),(-519,427,-513,430,"celadon_q2"),(-472,796,-462,799,"fuchsia_q")]:
    grow(*a)
