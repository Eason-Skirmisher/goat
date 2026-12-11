// ------------------------------------------------------------------
// PAGE: Report (bonus), at #/report
// What it does: The revenue and the best sellers.
// It calls: GET /api/report · GET /api/orders?status=PAID (all the calls are in js/api.js)
// To change it: Bonus: hide it in js/config.js if you do not write GET /api/report.
// ------------------------------------------------------------------
import { computed, onMounted } from "vue";
import { api } from "../api.js";
import { flavorFor } from "../flavors.js";
import { formatFen } from "../format.js";
import { useRequest } from "../use-request.js";
import DrinkImage from "../components/DrinkImage.js";
import ErrorBanner from "../components/ErrorBanner.js";

const BEST_SELLER_COUNT = 5;

// Counts the cups of the paid orders, drink by drink.
function countCupsByDrink(orders) {
  const counts = new Map();
  for (const cup of orders.flatMap((order) => order.cups ?? [])) {
    const current = counts.get(cup.drinkId) ?? { drinkId: cup.drinkId, name: cup.drinkName, cups: 0 };
    current.cups += 1;
    counts.set(cup.drinkId, current);
  }
  return [...counts.values()].sort((first, second) => second.cups - first.cups);
}

export default {
  name: "ReportPage",
  components: { DrinkImage, ErrorBanner },
  setup() {
    const report = useRequest(api.report);
    const paidOrders = useRequest(() => api.orders("PAID"), []);

    const averageFen = computed(() => {
      const value = report.data.value;
      return value && value.paidOrders > 0 ? Math.round(value.revenueFen / value.paidOrders) : null;
    });
    const bestSellers = computed(() => countCupsByDrink(paidOrders.data.value).slice(0, BEST_SELLER_COUNT));
    const maxCups = computed(() => Math.max(1, ...bestSellers.value.map((drink) => drink.cups)));

    function refresh() {
      report.load();
      paidOrders.load();
    }
    onMounted(refresh);

    return { report, paidOrders, averageFen, bestSellers, maxCups, refresh, formatFen, flavorFor };
  },
  template: `
    <section class="page" aria-labelledby="report-title">
      <div class="page-intro">
        <div>
          <h1 id="report-title">Report</h1>
          <p>Sales from paid orders.</p>
        </div>
        <button class="button-dark" type="button" :disabled="report.loading.value" @click="refresh">Refresh <span aria-hidden="true">↻</span></button>
      </div>

      <ErrorBanner v-if="report.error.value" :error="report.error.value" />
      <div class="metrics">
        <div class="metric"><span>Revenue</span><strong>{{ formatFen(report.data.value?.revenueFen) }}</strong></div>
        <div class="metric"><span>Paid orders</span><strong>{{ report.data.value?.paidOrders ?? "—" }}</strong></div>
        <div class="metric"><span>Average order</span><strong>{{ formatFen(averageFen) }}</strong></div>
      </div>

      <div class="card">
        <div class="card-heading">
          <h2>Best sellers</h2>
          <p>Cups in paid orders</p>
        </div>
        <ErrorBanner v-if="paidOrders.error.value" :error="paidOrders.error.value" />
        <ol class="bars">
          <li v-for="drink in bestSellers" :key="drink.drinkId" class="bar">
            <span class="bar-identity">
              <span class="bar-thumbnail"><DrinkImage :drink-id="drink.drinkId" :name="drink.name" /></span>
              <strong>{{ drink.name }}</strong>
            </span>
            <span class="bar-track" aria-hidden="true">
              <span class="bar-fill" :style="{ width: (100 * drink.cups / maxCups) + '%', backgroundColor: flavorFor(drink.drinkId).accent }"></span>
            </span>
            <span class="bar-value">{{ drink.cups }} {{ drink.cups === 1 ? "cup" : "cups" }}</span>
          </li>
        </ol>
        <p v-if="!paidOrders.loading.value && !paidOrders.error.value && bestSellers.length === 0" class="empty-state">No paid order yet.</p>
      </div>
    </section>
  `,
};
