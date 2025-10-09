const fpsEl = document.getElementById('fps') as HTMLSpanElement;
const resEl = document.getElementById('resolution') as HTMLSpanElement;
const imgEl = document.getElementById('frame') as HTMLImageElement;

// Dummy base64 PNG (1x1 black pixel) as placeholder; can be replaced with a real sample
const dummyBase64 =
  'iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR4nGNgYAAAAAMAASsJTYQAAAAASUVORK5CYII=';

function updateStats(fps: number, width: number, height: number): void {
  fpsEl.textContent = fps.toFixed(1);
  resEl.textContent = `${width}x${height}`;
}

function loadSample(): void {
  imgEl.src = `data:image/png;base64,${dummyBase64}`;
  updateStats(60, 1, 1);
}

window.addEventListener('DOMContentLoaded', () => {
  loadSample();
});


