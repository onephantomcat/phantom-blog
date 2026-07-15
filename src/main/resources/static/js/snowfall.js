(() => {
  if (window.matchMedia("(prefers-reduced-motion: reduce)").matches) return;
  const container = document.querySelector(".snow-container");
  if (!container) return;
  const count = window.innerWidth < 768 ? 20 : 42;
  const flakes = document.createDocumentFragment();
  for (let index = 0; index < count; index += 1) {
    const flake = document.createElement("span");
    const size = 5 + Math.random() * 9;
    flake.className = "snowflake";
    flake.textContent = "❄";
    flake.style.left = `${Math.random() * 100}%`;
    flake.style.opacity = `${0.26 + Math.random() * 0.62}`;
    flake.style.setProperty("--size", `${size}px`);
    flake.style.setProperty("--duration", `${8 + Math.random() * 9}s`);
    flake.style.setProperty("--delay", `${-Math.random() * 16}s`);
    flake.style.setProperty("--drift", `${-80 + Math.random() * 160}px`);
    flakes.appendChild(flake);
  }
  container.appendChild(flakes);
})();
