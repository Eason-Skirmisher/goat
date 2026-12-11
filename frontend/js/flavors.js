import { ref } from "vue";
import { FEATURED_DRINK_ID } from "./config.js";

const flavors = {
  D01: { field: "#ead8bf", deep: "#3a2a1a", accent: "#a8763e" },
  D02: { field: "#d9cdf0", deep: "#2e2150", accent: "#7b5cc4" },
  D03: { field: "#ffd447", deep: "#4a2f00", accent: "#e8820c" },
  D04: { field: "#ffb067", deep: "#4a1f05", accent: "#d4501a" },
  D05: { field: "#ff9fa0", deep: "#4d0f1a", accent: "#d62f4b" },
};
const toppingColors = { PEARL: "#2b1a20", COCONUT: "#f2efe4", PUDDING: "#f3c25c", REDBEAN: "#963738" };

export const flavorFor = (id) => flavors[id] ?? flavors.D02;
export const toppingColor = (code) => toppingColors[code] ?? "var(--accent)";
export const selectedFlavor = ref(FEATURED_DRINK_ID);
export const flavorChanging = ref(false);
export const flavorFading = ref(false);
export const reducesMotion = () => window.matchMedia("(prefers-reduced-motion: reduce)").matches;

let reveal;
let swapTimer;

function applyFlavor(id) {
  selectedFlavor.value = id;
  const { field, deep, accent } = flavorFor(id);
  Object.entries({ field, deep, accent }).forEach(([name, color]) => {
    document.documentElement.style.setProperty("--" + name, color);
  });
}

function finishReveal() {
  clearTimeout(swapTimer);
  reveal?.cancel();
  reveal = null;
  document.documentElement.style.setProperty("--page", flavorFor(selectedFlavor.value).field);
  flavorChanging.value = false;
  flavorFading.value = false;
}

export function selectFlavor(id, trigger, selectDrink) {
  if (trigger && flavorChanging.value) return;
  const wipe = document.getElementById("wipe");
  if (!trigger || !wipe?.animate || reducesMotion() || selectedFlavor.value === id) {
    applyFlavor(id);
    finishReveal();
    selectDrink?.();
    return;
  }

  const { left, top, width, height } = trigger.getBoundingClientRect();
  const x = left + width / 2;
  const y = top + height / 2;
  const radius = Math.hypot(Math.max(x, innerWidth - x), Math.max(y, innerHeight - y)) + 24;
  wipe.style.backgroundColor = flavorFor(id).field;
  flavorChanging.value = true;
  flavorFading.value = true;
  reveal = wipe.animate(
    [{ clipPath: `circle(0px at ${x}px ${y}px)` }, { clipPath: `circle(${radius}px at ${x}px ${y}px)` }],
    { duration: 740, easing: "cubic-bezier(.65,0,.3,1)", fill: "forwards" },
  );
  reveal.onfinish = finishReveal;
  swapTimer = setTimeout(() => {
    applyFlavor(id);
    selectDrink?.();
    flavorFading.value = false;
  }, 190);
}

export function animateCupBubbles(from, ticket, drinkId, toppings) {
  if (!from || !ticket || !from.animate || reducesMotion()) return;
  const start = from.getBoundingClientRect();
  const end = ticket.getBoundingClientRect();
  const x = start.left + start.width / 2;
  const y = start.top + start.height / 2;
  const colors = toppings.length ? toppings.map(toppingColor) : [flavorFor(drinkId).accent];

  for (let index = 0; index < 6; index += 1) {
    const bubble = document.createElement("span");
    bubble.className = "cup-bubble";
    bubble.setAttribute("aria-hidden", "true");
    Object.assign(bubble.style, { left: x + "px", top: y + "px", backgroundColor: colors[index % colors.length] });
    document.body.append(bubble);
    const dx = end.left + end.width / 2 - x + (index - 2.5) * 9;
    const dy = end.top + 56 - y;
    const animation = bubble.animate([
      { transform: "scale(.55)", opacity: 0 },
      { transform: `translate(${dx * .4}px, ${dy * .4 - 38}px)`, opacity: 1, offset: .45 },
      { transform: `translate(${dx}px, ${dy}px) scale(.35)`, opacity: 0 },
    ], { duration: 420, delay: index * 28, easing: "ease-out" });
    animation.onfinish = () => bubble.remove();
  }
}
