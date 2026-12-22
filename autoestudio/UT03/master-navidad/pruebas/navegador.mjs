// Recorre el sitio compilado con Chromium. Uso: npm run build && npm run test:navegador [carpeta de capturas]
import assert from 'node:assert/strict';
import { spawn } from 'node:child_process';
import { existsSync, readFileSync, readdirSync } from 'node:fs';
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
const piezas = (p) => p.evaluate(() => [...document.querySelectorAll('.capa-piezas > g')].map((g) => [g.dataset.pieza, g.getAttribute('transform'), g.style.opacity]));
const puntos = (p) => p.evaluate(() => [...document.querySelectorAll('.punto:not(.se-va)')].map((g) => g.getAttribute('transform')));

const texto = (p, s) => p.locator(s).textContent();
const ids = async (p) => (await piezas(p)).map(([id]) => id).toSorted();
const hash = (p) => new URL(p.url()).hash;
const lecciones = readdirSync('dist/ejercicios');

const pruebas = {
  async 'la portada enseña la semana y lleva a la primera lección'() {
    await pagina('/', {}, async (p) => {
      assert.equal(await p.locator('main .dia').count(), 7);
      assert.equal(await p.locator('main .dia a').count(), 9);
      assert.equal((await texto(p, '#seguir')).trim(), 'Empezar');
      await p.click('#seguir');
      await p.waitForURL('**/ejercicios/recepcion/**');
    });
  },
  async 'la portada continúa donde se dejó'() {
    await pagina('/ejercicios/biblioteca-1/#paso-3', {}, async (p) => {
      await p.goto(BASE);
      assert.equal((await texto(p, '#seguir')).trim(), 'Continuar');
      await p.click('#seguir');
      await p.waitForURL('**/ejercicios/biblioteca-1/#paso-3');
      // Una lección que ya no existe no rompe el botón.
      await p.evaluate(() => localStorage.setItem('navidad-psp:progreso', '{"marcas":{},"ultimo":{"slug":"borrada","paso":2}}'));
      await p.goto(BASE);
      assert.equal((await texto(p, '#seguir')).trim(), 'Empezar');
    });
  },
  async 'la portada cabe en el móvil'() {
    await pagina('/', { viewport: { width: 390, height: 844 } }, async (p) => {
      await espera(1500);
      assert.ok(await p.evaluate(() => document.documentElement.scrollWidth <= innerWidth));
      if (capturas) await p.screenshot({ path: `${capturas}/portada-movil.png`, fullPage: true });
    });
  },
  async 'los enlaces internos y sus anclas existen'() {
    const html = (ruta) => {
      const f = `dist${ruta.endsWith('/') ? `${ruta}index.html` : ruta}`;
      return existsSync(f) ? readFileSync(f, 'utf8') : null;
    };
    const rotos = [];
    for (const ruta of ['/', ...lecciones.map((l) => `/ejercicios/${l}/`)])
      for (const [, href] of html(ruta).matchAll(/href="([/#][^"]*)"/g)) {
        const [destino, ancla] = href.split('#');
        const doc = html(destino || ruta);
        // #paso-n lo resuelve la lección, no un id
        if (doc === null || (ancla && !/^paso-\d+$/.test(ancla) && !doc.includes(`id="${ancla}"`))) rotos.push(`${ruta} → ${href}`);
      }
    assert.deepEqual(rotos, []);
  },
  async 'cambios rápidos dejan solo el último paso'() {
    await pagina('/ejercicios/recepcion/#paso-6', {}, async (p) => {
      const esperadas = await ids(p);
      await p.evaluate(() => { for (const n of [1, 9, 2, 8, 3, 7, 4, 1, 9, 6]) document.querySelector(`[data-ir="${n - 1}"]`).click(); });
      await espera(2200);
      assert.deepEqual(await ids(p), esperadas);
    });
  },
  async 'saltar equivale a avanzar'() {
    await pagina('/ejercicios/recepcion/#paso-8', {}, async (p) => {
      const salto = await piezas(p);
      await p.goto(`${BASE}/ejercicios/recepcion/?avanzando`);
      for (let i = 0; i < 7; i++) await p.keyboard.press('ArrowRight');
      await espera(2200);
      assert.equal(hash(p), '#paso-8');
      assert.deepEqual(await piezas(p), salto);
    });
  },
  async 'la pausa detiene los mensajes'() {
    await pagina('/ejercicios/recepcion/#paso-6', {}, async (p) => {
      await espera(600);
      const antes = await puntos(p);
      await espera(200);
      assert.notDeepEqual(await puntos(p), antes);
      await p.keyboard.press(' ');
      const quieto = await puntos(p);
      await espera(300);
      assert.deepEqual(await puntos(p), quieto);
      await p.keyboard.press('r');
      await espera(700);
      assert.notDeepEqual(await puntos(p), quieto);
    });
  },
  async 'una pestaña oculta no provoca un salto'() {
    const contexto = await navegador.newContext();
    const p = await contexto.newPage();
    await p.clock.install();
    await p.goto(`${BASE}/ejercicios/recepcion/#paso-6`);
    await p.clock.pauseAt(Date.now() + 5000);
    await p.evaluate(() => document.querySelector('#repetir').click());
    await p.clock.runFor(1100);
    const x = async () => Number((await puntos(p))[0].match(/\(([-\d.]+)/)[1]);
    const antes = await x();
    await p.clock.fastForward(60_000);
    const largo = await p.evaluate(() => document.querySelector('[data-enlace]').getTotalLength());
    const avance = Math.abs((await x()) - antes);
    // 0,05 s de reloj por fotograma; se admiten dos fotogramas
    assert.ok(avance > 0 && avance <= (largo * 0.1) / 1.5 + 1, `avanzó ${avance} de ${largo}`);
    await contexto.close();
  },
  async 'el movimiento reducido deja la escena quieta'() {
    await pagina('/ejercicios/recepcion/#paso-8', { reducedMotion: 'reduce' }, async (p) => {
      const escena = () => p.evaluate(() => document.querySelector('.escena').outerHTML);
      const antes = await escena();
      await espera(500);
      assert.equal(await escena(), antes);
      assert.match(antes, /1 × new Socket/);
    });
  },
  async 'la cámara se queda quieta mientras la escena cabe'() {
    await pagina('/ejercicios/recepcion/', {}, async (p) => {
      const vista = () => p.getAttribute('.escena', 'viewBox');
      let cambios = 0;
      for (let i = 0, antes = await vista(); i < 8; i++) {
        await p.keyboard.press('ArrowRight');
        await espera(1000);
        const ahora = await vista();
        if (ahora !== antes) cambios++;
        antes = ahora;
      }
      assert.ok(cambios <= 3, `${cambios} movimientos`);
    });
  },
  async 'zoom con rueda, doble clic, teclas y botón'() {
    await pagina('/ejercicios/recepcion/#paso-6', {}, async (p) => {
      const ancho = async () => Number((await p.getAttribute('.escena', 'viewBox')).split(' ')[2]);
      const base = await ancho();
      const caja = await p.locator('.escena').boundingBox();
      await p.mouse.move(caja.x + 300, caja.y + 300);
      await p.keyboard.down('Control');
      await p.mouse.wheel(0, -200);
      await p.keyboard.up('Control');
      await espera(100);
      assert.ok((await ancho()) < base * 0.8);
      const antes = await p.getAttribute('.escena', 'viewBox');
      await p.mouse.down(); await p.mouse.move(caja.x + 360, caja.y + 330); await p.mouse.up();
      assert.notEqual(await p.getAttribute('.escena', 'viewBox'), antes);
      await p.click('#ajustar');
      await espera(500);
      assert.equal(await ancho(), base);
      assert.ok(await p.locator('#ajustar').isHidden());
      await p.mouse.dblclick(caja.x + 300, caja.y + 300);
      await espera(500);
      assert.ok(Math.abs((await ancho()) - base / 2) < 1);
      await p.keyboard.press('0');
      await espera(500);
      assert.equal(await ancho(), base);
      await p.keyboard.press('+');
      await espera(500);
      assert.ok((await ancho()) < base);
      await p.keyboard.press('ArrowLeft');
      await espera(1500);
      assert.ok(await p.locator('#ajustar').isHidden());
    });
  },
  async 'un paso inválido en la dirección abre el primero'() {
    for (const h of ['#paso-99', '#paso-0', '#cualquier-cosa'])
      await pagina(`/ejercicios/recepcion/${h}`, {}, async (p) => assert.equal(hash(p), '#paso-1'));
  },
  async 'las teclas respetan el control con foco y el diálogo'() {
    await pagina('/ejercicios/recepcion/', {}, async (p) => {
      const casilla = p.locator('.comprueba input').first();
      await casilla.focus();
      await p.keyboard.press(' ');
      await p.keyboard.press('ArrowRight');
      assert.ok(await casilla.isChecked());
      assert.equal(await p.getAttribute('#pausa', 'aria-pressed'), 'false');
      assert.equal(hash(p), '#paso-1');
      await p.click('#ver-enunciado');
      await p.keyboard.press('ArrowRight');
      assert.equal(hash(p), '#paso-1');
      assert.match(await texto(p, '#enunciado'), /puerto 2100/);
      await p.keyboard.press('Escape');
      await p.locator('#siguiente').focus();
      await p.keyboard.press('ArrowRight');
      assert.equal(hash(p), '#paso-2');
    });
  },
  async 'marcas y tema sobreviven a recargar'() {
    await pagina('/ejercicios/recepcion/', { colorScheme: 'light' }, async (p) => {
      for (const c of await p.locator('.comprueba input').all()) await c.check();
      assert.match(await texto(p, '.progreso strong'), /^1\//);
      await p.click('#tema');
      await p.reload();
      assert.ok(await p.locator('.comprueba input').first().isChecked());
      assert.match(await texto(p, '.progreso strong'), /^1\//);
      assert.equal(await p.evaluate(() => document.documentElement.dataset.tema), 'oscuro');
    });
  },
  async 'funciona con el almacenamiento bloqueado o corrupto'() {
    for (const guion of [
      () => Object.defineProperty(window, 'localStorage', { get() { throw new DOMException('bloqueado'); } }),
      () => { localStorage.setItem('navidad-psp:progreso', '{'); localStorage.setItem('navidad-psp:tema', '?'); },
    ]) {
      const contexto = await navegador.newContext();
      const p = await contexto.newPage();
      const errores = [];
      p.on('pageerror', (e) => errores.push(e.message));
      await p.addInitScript(guion);
      await p.goto(`${BASE}/ejercicios/recepcion/`);
      await p.click('#siguiente');
      await p.locator('.comprueba input').first().check();
      await p.click('#tema');
      assert.equal(hash(p), '#paso-2');
      assert.deepEqual(errores, []);
      await contexto.close();
    }
  },
  async 'sin JavaScript se lee todo'() {
    await pagina('/ejercicios/recepcion/', { javaScriptEnabled: false }, async (p) => {
      for (const a of await p.locator('[data-paso]').all()) assert.ok(await a.isVisible());
      assert.ok(await p.locator('.sin-js').isVisible());
    });
  },
};

/** Etiquetas fijas que se pisan o se salen, y desbordes de la página. */
const revisar = () => {
  const fallos = [];
  if (document.documentElement.scrollWidth > innerWidth) fallos.push('desplazamiento horizontal');
  const marco = document.querySelector('.escena').getBoundingClientRect();
  const cajas = [...document.querySelectorAll('.capa-sobre .etiqueta, .capa-hud .etiqueta')].map((e) => [e.textContent, e.getBoundingClientRect()]);
  const pisa = (a, b) => Math.min(a.right, b.right) - Math.max(a.left, b.left) > 2 && Math.min(a.bottom, b.bottom) - Math.max(a.top, b.top) > 2;
  cajas.forEach(([t, a], i) => {
    if (a.left < marco.left || a.right > marco.right || a.top < marco.top || a.bottom > marco.bottom) fallos.push(`«${t}» se sale`);
    for (const [u, b] of cajas.slice(i + 1)) if (pisa(a, b)) fallos.push(`«${t}» pisa «${u}»`);
    for (const c of document.querySelectorAll('.indicador, .controles, .leyenda')) if (pisa(a, c.getBoundingClientRect())) fallos.push(`«${t}» bajo los controles`);
  });
  return fallos;
};
for (const slug of lecciones)
  for (const [nombre, viewport] of Object.entries({ escritorio: { width: 1440, height: 900 }, movil: { width: 390, height: 844 } }))
    pruebas[`${slug}: todos los pasos en ${nombre}`] = () => pagina(`/ejercicios/${slug}/`, { viewport }, async (p) => {
      const total = await p.locator('[data-paso]').count();
      const fallos = [];
      for (let n = 1; n <= total; n++) {
        assert.equal(hash(p), `#paso-${n}`);
        await espera(2000);
        fallos.push(...(await p.evaluate(revisar)).map((f) => `paso ${n}: ${f}`));
        await foto(p, `${slug}-${nombre}-${n}`);
        if (n < total) await p.click('#siguiente');
      }
      assert.ok(await p.locator('#siguiente').isDisabled());
      assert.deepEqual(fallos, []);
    });

// Doce páginas a la vez: más rápido que en serie, sin ahogar los relojes de las animaciones.
const cola = Object.entries(pruebas);
let fallos = 0;
await Promise.all(Array.from({ length: 12 }, async () => {
  for (let t; (t = cola.shift());) {
    try { await t[1](); console.log('✔', t[0]); }
    catch (e) { fallos++; console.log('✖', t[0], '\n ', e.message); }
  }
}));
await navegador.close();
servidor.kill();
process.exit(fallos ? 1 : 0);
