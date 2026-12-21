// Recorre el sitio compilado con Chromium. Uso: npm run build && npm run test:navegador [carpeta de capturas]
import assert from 'node:assert/strict';
import { spawn } from 'node:child_process';
import { chromium } from 'playwright-core';

const PUERTO = 4329;
const BASE = `http://localhost:${PUERTO}`;
const capturas = process.argv[2];
const servidor = spawn(process.execPath, ['node_modules/astro/bin/astro.mjs', 'preview', '--port', String(PUERTO)], { stdio: 'ignore' });
const espera = (ms) => new Promise((r) => setTimeout(r, ms));
for (let i = 0; ; i++) {
  if (await fetch(BASE).then(() => true, () => false)) break;
  if (i > 50) throw new Error('astro preview no arranca');
  await espera(100);
}
const navegador = await chromium.launch({ executablePath: process.env.CHROMIUM ?? '/usr/bin/chromium' });

/** Abre una página propia y falla si la consola da errores. */
async function pagina(ruta, opciones, prueba) {
  const contexto = await navegador.newContext({ viewport: { width: 1440, height: 900 }, ...opciones });
  const p = await contexto.newPage();
  const errores = [];
  p.on('pageerror', (e) => errores.push(e.message));
  p.on('console', (m) => m.type() === 'error' && errores.push(m.text()));
  await p.goto(BASE + ruta);
  await prueba(p);
  assert.deepEqual(errores, [], `${ruta}: errores de consola`);
  await contexto.close();
}
const foto = (p, nombre) => capturas && p.screenshot({ path: `${capturas}/${nombre}.png` });
const piezas = (p) => p.evaluate(() => [...document.querySelectorAll('.capa-piezas > g')].map((g) => [g.dataset.pieza, g.getAttribute('style')]));
const puntos = (p) => p.evaluate(() => [...document.querySelectorAll('.punto')].map((g) => g.getAttribute('transform')));

const pruebas = {
  async 'cambios rápidos dejan solo el último paso'() {
    await pagina('/laboratorio/', {}, async (p) => {
      await p.evaluate(() => { for (let i = 0; i < 10; i++) escenario.ir(pasos[i % 3], true); });
      await espera(700);
      const ids = (await piezas(p)).map(([id]) => id).toSorted();
      assert.deepEqual(ids, await p.evaluate(() => pasos[0].piezas.map((x) => x.id).toSorted()));
    });
  },
  async 'saltar equivale a avanzar'() {
    await pagina('/laboratorio/', {}, async (p) => {
      await p.evaluate(() => escenario.ir(pasos[2], false));
      const salto = await piezas(p);
      await p.evaluate(() => { escenario.ir(pasos[0], false); escenario.ir(pasos[1], true); escenario.ir(pasos[2], true); });
      await espera(700);
      assert.deepEqual(await piezas(p), salto);
    });
  },
  async 'la pausa detiene los mensajes'() {
    await pagina('/laboratorio/', {}, async (p) => {
      await espera(600);
      const antes = await puntos(p);
      await espera(200);
      assert.notDeepEqual(await puntos(p), antes);
      await p.evaluate(() => escenario.pausar(true));
      const quieto = await puntos(p);
      await espera(300);
      assert.deepEqual(await puntos(p), quieto);
    });
  },
  async 'una pestaña oculta no provoca un salto'() {
    const contexto = await navegador.newContext();
    const p = await contexto.newPage();
    await p.clock.install();
    await p.goto(`${BASE}/laboratorio/`);
    await p.clock.pauseAt(Date.now() + 5000);
    await p.evaluate(() => escenario.repetir());
    await p.clock.runFor(500);
    const x = async () => Number((await puntos(p))[0].match(/\(([-\d.]+)/)[1]);
    const antes = await x();
    await p.clock.fastForward(60_000);
    const largo = await p.evaluate(() => document.querySelector('[data-enlace]').getTotalLength());
    const avance = Math.abs((await x()) - antes);
    // 0,05 s de reloj por fotograma; se admiten dos fotogramas
    assert.ok(avance <= (largo * 0.1) / 1.1 + 1, `avanzó ${avance} de ${largo}`);
    await contexto.close();
  },
  async 'el movimiento reducido deja la escena quieta'() {
    await pagina('/laboratorio/', { reducedMotion: 'reduce' }, async (p) => {
      await p.evaluate(() => escenario.ir(pasos[2], true));
      const foto1 = await p.evaluate(() => document.querySelector('svg').outerHTML);
      await foto(p, 'reducido');
      await espera(500);
      assert.equal(await p.evaluate(() => document.querySelector('svg').outerHTML), foto1);
      assert.match(foto1, /1 × rehusada/);
    });
  },
  async 'capturas'() {
    if (!capturas) return;
    await Promise.all(['claro', 'oscuro'].map((tema) => pagina('/laboratorio/', {}, async (p) => {
      await p.evaluate((t) => { document.documentElement.dataset.tema = t; }, tema);
      for (const i of [0, 1, 2]) {
        await p.evaluate((n) => escenario.ir(pasos[n], true), i);
        await espera(900);
        await foto(p, `lab-${tema}-${i}`);
      }
    })));
  },
};

const fallos = (await Promise.all(Object.entries(pruebas).map(async ([nombre, prueba]) => {
  try { await prueba(); console.log('✔', nombre); return 0; }
  catch (e) { console.log('✖', nombre, '\n ', e.message); return 1; }
}))).reduce((a, b) => a + b, 0);
await navegador.close();
servidor.kill();
process.exit(fallos ? 1 : 0);
