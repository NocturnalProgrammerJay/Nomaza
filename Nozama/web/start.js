// Runs the Java app inside the page. nozama.jar must sit next to this file.
(async () => {
  const wait = document.getElementById('wait'), screen = document.getElementById('screen');
  try {
    await cheerpjInit({ version: 17, status: 'none' });
    cheerpjCreateDisplay(1240, 760, screen);
    new MutationObserver((_, o) => { if (screen.querySelector('canvas')) { wait.remove(); o.disconnect(); } }).observe(screen, { childList: true, subtree: true });
    const jar = `/app${new URL('nozama.jar', location.href).pathname}`;
    console.log('java ended', await cheerpjRunMain('NozamaGui.Start', jar, 'web'));
  } catch (e) { console.error(e); wait.textContent = 'Java didn’t load. Check your connection and refresh the page.'; }
})();
