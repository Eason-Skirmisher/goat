// ------------------------------------------------------------------
// PAGE: Counter, at #/counter
// What it does: Choose a customer, start an order, add or remove cups, pay or cancel.
// The requests for this page are in js/api.js.
// To change it: The biggest page. Change it step by step, and test after each change.
// ------------------------------------------------------------------
import { computed, onMounted, reactive, ref, watch } from "vue";
import { api } from "../api.js";
import { animateCupBubbles, flavorChanging, flavorFading, reducesMotion, selectedFlavor, selectFlavor, toppingColor } from "../flavors.js";
import { ICE_VALUES, SIZES, describeCup, formatFen, iceLabel, plural, toppingLabel } from "../format.js";
import { linkTo, route } from "../router.js";
import { useRequest } from "../use-request.js";
import DrinkImage from "../components/DrinkImage.js";
import ErrorBanner from "../components/ErrorBanner.js";

// The order in progress survives a reload of the page.
const ORDER_KEY = "bubble-co.current-order";

// The browser keeps the id in localStorage. In a private window, localStorage can fail: then we do nothing.
function rememberOrder(orderId) {
  try {
    window.localStorage.setItem(ORDER_KEY, String(orderId));
  } catch {
    // nothing to do
  }
}

function forgetOrder() {
  try {
    window.localStorage.removeItem(ORDER_KEY);
  } catch {
    // nothing to do
  }
}

function rememberedOrderId() {
  try {
    return window.localStorage.getItem(ORDER_KEY);
  } catch {
    return null;
  }
}

export default {
  name: "CounterPage",
  components: { DrinkImage, ErrorBanner },
  setup() {
    const drinks = useRequest(api.drinks, []);
    const toppings = useRequest(api.toppings, []);
    const customers = useRequest(api.customers, []);

    const customerId = ref("");
    const order = ref(null);
    const busy = ref(false);
    const orderError = ref(null);
    const cupError = ref(null);
    const choice = reactive({ drink: null, size: "M", ice: "NORMAL", toppings: [] });

    const ticket = ref(null);
    const printedCupId = ref(null);

    const cups = computed(() => order.value?.cups ?? []);
    const cupsTotal = computed(() => cups.value.reduce((sum, cup) => sum + (cup.priceFen ?? 0), 0));
    const isOpen = computed(() => order.value?.status === "NEW");
    function chooseDrink(drink, trigger, size = "M") {
      selectFlavor(drink.id, trigger, () => {
        Object.assign(choice, { drink, size, ice: "NORMAL", toppings: [] });
        cupError.value = null;
      });
    }

    function showTicket() {
      ticket.value?.scrollIntoView({ behavior: reducesMotion() ? "instant" : "smooth", block: "start" });
      ticket.value?.focus({ preventScroll: true });
    }

    // Runs one action on the order (add or remove a cup, pay, cancel).
    // While it runs, busy is true: the buttons are disabled. If the API says no, the error goes in errorRef.
    // Returns true if it worked.
    async function runOrderAction(action, errorRef) {
      busy.value = true;
      errorRef.value = null;
      try {
        await action();
        return true;
      } catch (error) {
        errorRef.value = error;
        return false;
      } finally {
        busy.value = false;
      }
    }

    async function addCup(event) {
      if (!choice.drink || busy.value || flavorChanging.value) return;
      if (!order.value && customerId.value === "") {
        cupError.value = new Error("Choose a customer on the order ticket first.");
        return;
      }
      const trigger = event.currentTarget;
      let addedCup;
      const added = await runOrderAction(async () => {
        if (!order.value) {
          order.value = await api.createOrder(Number(customerId.value));
          rememberOrder(order.value.id);
        }
        addedCup = await api.addCup(order.value.id, {
          drinkId: choice.drink.id, size: choice.size, ice: choice.ice, toppings: [...choice.toppings],
        });
        order.value = await api.order(order.value.id);
      }, cupError);
      if (added) {
        printedCupId.value = addedCup.id;
        animateCupBubbles(trigger, ticket.value, addedCup.drinkId, addedCup.toppings ?? choice.toppings);
      }
    }

    const removeCup = (cupId) => runOrderAction(async () => {
      await api.removeCup(order.value.id, cupId);
      order.value.cups = order.value.cups.filter((cup) => cup.id !== cupId);
    }, orderError);

    const pay = () => runOrderAction(async () => {
      await api.payOrder(order.value.id);
      order.value = await api.order(order.value.id);
      forgetOrder();
    }, orderError);

    const cancel = () => runOrderAction(async () => {
      await api.cancelOrder(order.value.id);
      order.value = await api.order(order.value.id);
      forgetOrder();
    }, orderError);

    function startNewOrder() {
      order.value = null;
      orderError.value = null;
      forgetOrder();
      printedCupId.value = null;
    }

    async function restoreOrder() {
      const orderId = rememberedOrderId();
      if (orderId === null) {
        return;
      }
      try {
        const saved = await api.order(orderId);
        if (saved.status === "NEW") {
          order.value = saved;
          customerId.value = String(saved.customerId);
          return;
        }
      } catch { /* the order is gone: start again */ }
      forgetOrder();
    }

    function openDrinkFromLink() {
      const menu = drinks.data.value;
      const linkedDrink = menu.find((drink) => drink.id === route.query.drink);
      const drink = linkedDrink ?? menu.find((item) => item.id === selectedFlavor.value) ?? menu[0];
      if (drink) {
        chooseDrink(drink, null, linkedDrink && route.query.size === "L" ? "L" : "M");
      }
    }

    async function loadDrinks() {
      await drinks.load();
      openDrinkFromLink();
    }

    onMounted(() => Promise.all([loadDrinks(), toppings.load(), customers.load(), restoreOrder()]));
    watch(() => route.query.drink, openDrinkFromLink);

    return {
      drinks, toppings, customers, customerId, order, cups, cupsTotal, isOpen, busy, ticket, printedCupId,
      orderError, cupError, choice, flavorFading, flavorChanging, chooseDrink, showTicket,
      addCup, removeCup, pay, cancel, startNewOrder, loadDrinks,
      ICE_VALUES, SIZES, describeCup, formatFen, iceLabel, plural, toppingColor, toppingLabel, linkTo,
    };
  },
  template: `
    <section class="page counter-page" aria-labelledby="counter-title">
      <div class="page-intro">
        <h1 id="counter-title">Counter</h1>
        <button v-if="cups.length" class="button-light counter-ticket-link" type="button" @click="showTicket">Your order · {{ cups.length }}</button>
      </div>

      <div class="counter-layout">
        <div class="counter-builder">
          <ErrorBanner v-if="drinks.error.value" :error="drinks.error.value" retry @retry="loadDrinks" />
          <div v-if="drinks.loading.value" class="empty-state" role="status">Loading drinks…</div>
          <div v-else-if="drinks.data.value.length" class="flavor-picker counter-picker" role="group" aria-label="Drink">
            <button v-for="drink in drinks.data.value" :key="drink.id" class="flavor-pick" type="button"
                    :aria-pressed="choice.drink?.id === drink.id" :disabled="busy" @click="chooseDrink(drink, $event.currentTarget)">
              <DrinkImage :drink-id="drink.id" :name="drink.name" />
              <strong>{{ drink.name }}</strong>
              <small>{{ formatFen(drink.priceMFen) }}</small>
            </button>
          </div>
          <div v-else-if="!drinks.error.value" class="empty-state">The menu is empty.</div>

          <div v-if="choice.drink" class="cup-builder flavor-fade" :class="{ 'is-fading': flavorFading }">
            <fieldset class="choice-row" :disabled="busy">
              <legend>Size</legend>
              <label v-for="size in SIZES" :key="size" class="choice-pill">
                <input v-model="choice.size" type="radio" name="size" :value="size">
                <span>{{ size }} <small>{{ formatFen(size === "M" ? choice.drink.priceMFen : choice.drink.priceLFen) }}</small></span>
              </label>
            </fieldset>
            <fieldset class="choice-row" :disabled="busy">
              <legend>Ice</legend>
              <label v-for="ice in ICE_VALUES" :key="ice" class="choice-pill">
                <input v-model="choice.ice" type="radio" name="ice" :value="ice">
                <span>{{ iceLabel(ice) }}</span>
              </label>
            </fieldset>
            <fieldset class="choice-row counter-toppings" :disabled="busy">
              <legend>Toppings</legend>
              <ErrorBanner v-if="toppings.error.value" :error="toppings.error.value" retry @retry="toppings.load" />
              <label v-for="topping in toppings.data.value" :key="topping.code" class="choice-pill">
                <input v-model="choice.toppings" type="checkbox" :value="topping.code">
                <span>
                  <i class="topping-dot" :style="{ backgroundColor: toppingColor(topping.code) }" aria-hidden="true"></i>
                  {{ toppingLabel(topping.code) }} <small>+{{ formatFen(topping.priceFen) }}</small>
                </span>
              </label>
            </fieldset>
            <ErrorBanner v-if="cupError" :error="cupError" />
            <button class="button-dark counter-add" type="button"
                    :disabled="busy || flavorChanging || (order !== null && !isOpen)" @click="addCup">Add cup</button>
          </div>
        </div>

        <aside ref="ticket" class="order-ticket" tabindex="-1" aria-labelledby="ticket-title">
          <div class="ticket-heading">
            <div>
              <h2 id="ticket-title">{{ order ? "Order #" + order.id : "New order" }}</h2>
              <p role="status">{{ plural(cups.length, "cup") }}</p>
            </div>
            <span v-if="order" class="status-pill" :data-status="order.status">{{ order.status }}</span>
          </div>

          <div class="ticket-customer">
            <label for="counter-customer">Customer</label>
            <a class="text-link" :href="linkTo('/customers')">New customer</a>
            <select id="counter-customer" v-model="customerId" :disabled="order !== null || busy || customers.loading.value">
              <option value="" disabled>{{ customers.loading.value ? "Loading customers…" : "Choose a customer" }}</option>
              <option v-for="customer in customers.data.value" :key="customer.id" :value="String(customer.id)">
                {{ customer.name }} · {{ customer.type }}
              </option>
            </select>
          </div>
          <ErrorBanner v-if="customers.error.value" :error="customers.error.value" retry @retry="customers.load" />

          <div v-if="!cups.length" class="ticket-empty">
            <svg viewBox="0 0 80 100" width="44" height="55" fill="none" stroke="currentColor" stroke-width="3"
                 stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
              <path d="M18 32h44l-5 60H23z" stroke-dasharray=".1 7"/><path d="M14 32h52M46 32l7-22 11-4"/>
            </svg>
            <p>No cups yet</p>
          </div>
          <ul v-else class="ticket-items">
            <li v-for="cup in cups" :key="cup.id" class="ticket-item" :class="{ 'ticket-printed': cup.id === printedCupId }">
              <strong>{{ cup.drinkName }}</strong>
              <strong>{{ formatFen(cup.priceFen) }}</strong>
              <small>{{ describeCup(cup) }}</small>
              <button v-if="isOpen" class="ticket-remove" type="button" :disabled="busy"
                      :aria-label="'Remove ' + cup.drinkName" @click="removeCup(cup.id)">Remove</button>
            </li>
          </ul>

          <dl v-if="order && order.status === 'PAID'" class="ticket-totals">
            <div><dt>Subtotal</dt><dd>{{ formatFen(order.subtotalFen) }}</dd></div>
            <div><dt>Discount · {{ order.promotion }}</dt><dd>− {{ formatFen(order.discountFen) }}</dd></div>
            <div class="ticket-total"><dt>Total paid</dt><dd>{{ formatFen(order.totalFen) }}</dd></div>
          </dl>
          <dl v-else class="ticket-totals">
            <div class="ticket-total"><dt>Subtotal</dt><dd>{{ formatFen(cupsTotal) }}</dd></div>
          </dl>
          <span class="ticket-barcode" aria-hidden="true"></span>
          <ErrorBanner v-if="orderError" :error="orderError" />

          <div v-if="!order || isOpen" class="ticket-actions">
            <button class="button-dark button-wide" type="button" :disabled="!order || !cups.length || busy" @click="pay">Pay</button>
            <button v-if="isOpen" class="ticket-secondary" type="button" :disabled="busy" @click="cancel">Cancel the order</button>
          </div>
          <div v-else class="ticket-actions">
            <button class="button-dark button-wide" type="button" @click="startNewOrder">Start a new order</button>
            <a class="ticket-secondary" :href="linkTo('/orders', { id: order.id })">See the receipt</a>
          </div>
        </aside>
      </div>
    </section>
  `,
};
