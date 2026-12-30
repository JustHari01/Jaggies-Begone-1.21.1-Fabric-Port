from pathlib import Path
import moderngl as gl
import struct
ctx=gl.create_standalone_context(require=330)
s=Path("src/main/resources/assets/minecraft/shaders/program")
program=ctx.program(vertex_shader=(s/"jaggies_fxaa.vsh").read_text(),fragment_shader=(s/"jaggies_fxaa.fsh").read_text())
n=64
program["OutSize"].value=(n,n)
program["ProjMat"].write(struct.pack("16f",2/n,0,0,0,0,2/n,0,0,0,0,1,0,-1,-1,0,1))
quad=ctx.vertex_array(program,[(ctx.buffer(struct.pack("8f",0,0,n,0,0,n,n,n)),"2f","Position")])
target=ctx.simple_framebuffer((n,n))
target.use()
for name,pattern in [("flat",lambda x,y:93),("vertical",lambda x,y:255*(x>=32)),("diagonal",lambda x,y:255*(x>y*0.5+12))]:
    src=bytes(pattern(x,y) for y in range(n) for x in range(n) for channel in range(3))
    tex=ctx.texture((n,n),3,src)
    tex.filter=(gl.LINEAR,gl.LINEAR)
    tex.use()
    quad.render(gl.TRIANGLE_STRIP)
    out=target.read(components=3)
    changed=sum(a!=b for a,b in zip(src,out))//3
    if name=="diagonal":
        assert changed>40 and all(abs(i%n-(i//n)*0.5-12)<4 for i in range(n*n) if src[i*3]!=out[i*3])
    else: assert changed==0
    print("PASS",name,changed)

