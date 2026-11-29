#!/usr/bin/env python3
"""Pruebas aisladas de las cinco novedades docentes; nunca arranca main infinitos."""
from pathlib import Path
import argparse,json,subprocess,tempfile
from datetime import datetime

ROOT=Path(__file__).resolve().parents[1]
CASES=[('10_Sinc_y_wait/Synchronized/Synchronized_y_wait-aula','waitsync.WaitSync','wait'),
       ('08_Contador/Synchronized/Synchronized_estatico-aula','sync.Sync','sync'),
       ('09_Herreria/Semaforos/Herreria-solucion-aula-semaforos','herreriasemaforosolo.Inicio','largo'),
       ('03_Gallinas_y_Buitres/Semaforos/Gallinas_y_Buitres-solucion-aula-semaforos','gallinasbuitre202526.GallinasBuitre202526','largo'),
       ('02_Heladeria/Synchronized/Heladería-solucion-aula-synchronized','helado.Iniciador','nevera')]
HARNESSES={
'sync':'''public class Prueba {
 public static void main(String[] args) throws Exception {
  Thread[] hilos=new Thread[8];
  for(int i=0;i<8;i++){Runnable tarea=i%2==0?new sync.ClaseA():new sync.ClaseB();
   hilos[i]=new Thread(()->{for(int n=0;n<100;n++)tarea.run();});}
  for(Thread h:hilos)h.start(); for(Thread h:hilos)h.join();
  if(sync.ClaseA.valor!=0)throw new AssertionError("Contador no nulo");
  System.out.println("FIN_TEST: 800 operaciones, valor=0");
 }
}''',
'wait':'''public class Prueba {
 public static void main(String[] args) throws Exception {
  waitsync.Almacen a=new waitsync.Almacen(); int[] recibidos={0};
  Thread p=new Thread(()->{try{for(int i=0;i<20;i++)a.añadir(""+i);}catch(Exception e){throw new RuntimeException(e);}});
  Thread c=new Thread(()->{try{for(int i=0;i<20;i++){a.sacar();recibidos[0]++;}}catch(Exception e){throw new RuntimeException(e);}});
  p.setDaemon(true);c.setDaemon(true);p.start();c.start();p.join(3000);c.join(3000);
  if(p.isAlive()||c.isAlive()||recibidos[0]!=20||!waitsync.Almacen.pila.empty())throw new AssertionError("Transferencia incompleta");
  System.out.println("FIN_TEST: 20 mensajes transferidos");
 }
}''',
'nevera':'''public class Prueba {
 public static void main(String[] args) throws Exception {
  helado.Nevera n=new helado.Nevera();int[] comidos={0};
  Thread p=new Thread(()->{for(int i=0;i<40;i++)n.meterHelado(new helado.Helado());});
  Thread c=new Thread(()->{for(int i=0;i<40;i++){n.sacarHelado();comidos[0]++;}});
  p.setDaemon(true);c.setDaemon(true);p.start();c.start();p.join(3000);c.join(3000);
  if(p.isAlive()||c.isAlive()||comidos[0]!=40)throw new AssertionError("Transferencia incompleta");
  System.out.println("FIN_TEST: 40 helados transferidos; no se prueba el main infinito");
 }
}'''
}
def main():
 p=argparse.ArgumentParser(description=__doc__)
 p.add_argument('--largos',action='store_true',help='Ejecuta originales de 7/30 segundos, con timeout 45 s')
 p.add_argument('--informe',type=Path)
 args=p.parse_args();results=[]
 for folder,main_class,kind in CASES:
  item={'project':folder,'main_class':main_class,'release':17}
  with tempfile.TemporaryDirectory(prefix='psp-docente-') as tmp:
   src=sorted((ROOT/'practicas/UT02'/folder).rglob('*.java'))
   compile=subprocess.run(['javac','--release','17','-encoding','UTF-8','-d',tmp,*map(str,src)],capture_output=True,text=True,timeout=30)
   item.update(compile_returncode=compile.returncode,compile_stderr=compile.stderr)
   if compile.returncode==0:
    entry=main_class
    if kind in HARNESSES:
     f=Path(tmp)/'Prueba.java';f.write_text(HARNESSES[kind])
     subprocess.run(['javac','--release','17','-encoding','UTF-8','-cp',tmp,'-d',tmp,str(f)],check=True,capture_output=True,text=True)
     entry='Prueba';item['execution_kind']='Prueba finita de clases originales; main no ejecutado'
    elif not args.largos:
     item['execution_kind']='Solo compilación; requiere --largos';results.append(item);continue
    else:item['execution_kind']='Main original sin modificaciones, con límite temporal'
    try:
     run=subprocess.run(['java','-Dfile.encoding=UTF-8','-cp',tmp,entry],capture_output=True,text=True,timeout=45)
     item.update(returncode=run.returncode,stdout=run.stdout,stderr=run.stderr)
    except subprocess.TimeoutExpired as e:
     item.update(status='timeout',limit_seconds=45,
                 stdout=(e.stdout or b'').decode('utf-8',errors='replace') if isinstance(e.stdout,bytes) else e.stdout,
                 stderr=(e.stderr or b'').decode('utf-8',errors='replace') if isinstance(e.stderr,bytes) else e.stderr)
  results.append(item)
 report={'date':datetime.now().astimezone().isoformat(),'platform':'Linux','jdk':'OpenJDK 25.0.5; compilación --release 17','results':results}
 if args.informe:
  args.informe.parent.mkdir(parents=True,exist_ok=True);args.informe.write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n')
 for item in results:
  print(item['project'], 'compila='+str(item['compile_returncode']==0),
        'estado='+str(item.get('status',item.get('returncode',item['execution_kind']))))

if __name__=='__main__':main()
