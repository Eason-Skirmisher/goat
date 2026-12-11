import { computed, onMounted, ref } from "vue";
import { api } from "../api.js";
import { flavorFading, selectedFlavor, selectFlavor } from "../flavors.js";
import { formatFen, kindLabel, SIZES } from "../format.js";
import { linkTo } from "../router.js";
import { useRequest } from "../use-request.js";
import DrinkImage from "../components/DrinkImage.js";
import ErrorBanner from "../components/ErrorBanner.js";

export default {
  name: "HomePage",
  components: { DrinkImage, ErrorBanner },
  setup() {
    const drinks = useRequest(api.drinks, []);
    const size = ref("M");
    const featured = computed(() =>
      drinks.data.value.find((drink) => drink.id === selectedFlavor.value) ?? drinks.data.value[0]);

    async function loadDrinks() {
      await drinks.load();
      if (featured.value && featured.value.id !== selectedFlavor.value) {
        selectFlavor(featured.value.id);
      }
    }
    onMounted(loadDrinks);

    return { drinks, featured, size, SIZES, flavorFading, selectFlavor, loadDrinks, formatFen, kindLabel, linkTo };
  },
  template: `
    <section class="page home-page" aria-label="Bubble &amp; Co menu highlights">
      <ErrorBanner v-if="drinks.error.value" :error="drinks.error.value" retry @retry="loadDrinks" />
      <div v-else-if="drinks.loading.value" class="empty-state" role="status">Loading drinks…</div>
      <div v-else-if="!featured" class="empty-state">The menu is empty.</div>
      <template v-if="featured">
        <div class="flavor-hero">
          <div class="flavor-hero-copy flavor-fade" :class="{ 'is-fading': flavorFading }">
            <p class="flavor-kind">{{ kindLabel(featured.kind) }}</p>
            <h1>{{ featured.name }}</h1>
            <div class="hero-sizes" role="group" aria-label="Cup size">
              <button v-for="option in SIZES" :key="option" type="button" :aria-pressed="size === option" @click="size = option">
                <strong>{{ option }}</strong>
                <span>{{ formatFen(option === 'M' ? featured.priceMFen : featured.priceLFen) }}</span>
              </button>
            </div>
            <a class="button-dark hero-action" :href="linkTo('/counter', { drink: featured.id, size })">Order this drink</a>
          </div>
          <div class="flavor-stage">
            <div class="flavor-shadow" aria-hidden="true"></div>
            <div class="flavor-float">
              <div class="hero-cup flavor-fade" :class="{ 'is-fading': flavorFading }">
                <DrinkImage :drink-id="featured.id" :name="featured.name" />
              </div>
            </div>
          </div>
        </div>
        <div class="flavor-picker home-picker" role="group" aria-label="Choose a drink">
          <button v-for="drink in drinks.data.value" :key="drink.id" class="flavor-pick" type="button"
                  :aria-pressed="featured.id === drink.id" @click="selectFlavor(drink.id, $event.currentTarget)">
            <DrinkImage :drink-id="drink.id" :name="drink.name" />
            <strong>{{ drink.name }}</strong>
            <small>{{ formatFen(drink.priceMFen) }}</small>
          </button>
        </div>
      </template>
    </section>
  `,
};
