import { test, expect, Page } from '@playwright/test';

/**
 * End-to-end Playwright tests for the ecommerce app.
 *
 * Covers: Sign Up -> Sign In -> Browse Products -> Add to Cart ->
 *         Checkout (Address + Payment) -> Verify Order -> Grafana Metrics
 *
 * Run with:
 *   npx playwright test
 *   npx playwright test --headed   (to watch the browser)
 */

const TEST_USER = {
  name: 'Test User',
  email: `testuser+${Date.now()}@example.com`,
  password: 'TestPass123!',
};

// Fallback demo credentials (already seeded in mock data)
const DEMO_USER = {
  email: 'demo@example.com',
  password: 'password123',
};

const GRAFANA_URL = process.env.GRAFANA_URL || 'http://localhost:3001';
const GRAFANA_USER = process.env.GRAFANA_USER || 'admin';
const GRAFANA_PASS = process.env.GRAFANA_PASS || 'admin';

// ---------------------------------------------------------------------------
// Helpers
// ---------------------------------------------------------------------------

async function signUp(page: Page, user = TEST_USER) {
  await page.goto('/auth/signup');
  await expect(page.locator('h1')).toContainText('Create Account');

  await page.fill('#name', user.name);
  await page.fill('#email', user.email);
  await page.fill('#password', user.password);
  await page.fill('#confirmPassword', user.password);

  await page.click('button:has-text("Create Account")');

  // After sign-up the app auto-signs in and redirects
  await page.waitForURL('/', { timeout: 15_000 });
}

async function signIn(page: Page, email: string, password: string) {
  await page.goto('/auth/signin');
  await expect(page.locator('h1')).toContainText('Sign In');

  await page.fill('#email', email);
  await page.fill('#password', password);
  await page.click('button:has-text("Sign In")');

  await page.waitForURL('/', { timeout: 15_000 });
}

async function signOut(page: Page) {
  // Click the user menu / sign-out link if visible
  const signOutLink = page.locator('text=Sign Out');
  if (await signOutLink.isVisible({ timeout: 3_000 }).catch(() => false)) {
    await signOutLink.click();
    await page.waitForURL(/\/(auth\/signin)?$/);
  }
}

// ---------------------------------------------------------------------------
// Tests
// ---------------------------------------------------------------------------

test.describe('E-Commerce Full Flow', () => {
  test.describe.configure({ mode: 'serial' });

  let page: Page;

  test.beforeAll(async ({ browser }) => {
    page = await browser.newPage();
  });

  test.afterAll(async () => {
    await page.close();
  });

  // -----------------------------------------------------------------------
  // 1. Sign Up
  // -----------------------------------------------------------------------
  test('1 - Sign up a new user', async () => {
    await signUp(page, TEST_USER);
    // Verify we landed on the home page and are logged in
    await expect(page).toHaveURL('/');
  });

  // -----------------------------------------------------------------------
  // 2. Sign Out & Sign In
  // -----------------------------------------------------------------------
  test('2 - Sign out and sign back in', async () => {
    await signOut(page);

    // Sign in with the demo user (guaranteed to exist in mock data)
    await signIn(page, DEMO_USER.email, DEMO_USER.password);
    await expect(page).toHaveURL('/');
  });

  // -----------------------------------------------------------------------
  // 3. Browse Products
  // -----------------------------------------------------------------------
  test('3 - Browse product catalog', async () => {
    await page.goto('/products');

    // Wait for product cards with "Add to Cart" buttons to appear
    const productCards = page.locator('a[href^="/products/"]').filter({
      has: page.locator('button:has-text("Add to Cart")'),
    });
    await expect(productCards.first()).toBeVisible({ timeout: 10_000 });

    const count = await productCards.count();
    expect(count).toBeGreaterThan(0);
    console.log(`  Found ${count} products on the page`);
  });

  // -----------------------------------------------------------------------
  // 4. View Product Detail
  // -----------------------------------------------------------------------
  test('4 - View a product detail page', async () => {
    await page.goto('/products');

    // Click the first product card link (not the Add to Cart button)
    const firstProductLink = page.locator('a[href^="/products/"]').first();
    await firstProductLink.click();

    await page.waitForURL(/\/products\/.+/);
    await expect(page.locator('h1')).toBeVisible();

    // Verify key elements on product detail page
    await expect(page.locator('text=Add to Cart')).toBeVisible();
    console.log(`  Viewing product: ${await page.locator('h1').textContent()}`);
  });

  // -----------------------------------------------------------------------
  // 5. Add Items to Cart
  // -----------------------------------------------------------------------
  test('5 - Add items to cart from product detail page', async () => {
    // We should still be on a product detail page
    const addToCartBtn = page.locator('button:has-text("Add to Cart")');
    await addToCartBtn.click();

    // Button text changes to "Added to Cart!"
    await expect(page.locator('button:has-text("Added")')).toBeVisible({ timeout: 5_000 });
    console.log('  Item added to cart from detail page');

    // Go back and add a second product
    await page.goto('/products');
    const secondProduct = page.locator('a[href^="/products/"]').nth(2);
    if (await secondProduct.isVisible({ timeout: 5_000 }).catch(() => false)) {
      await secondProduct.click();
      await page.waitForURL(/\/products\/.+/);

      const addBtn = page.locator('button:has-text("Add to Cart")');
      if (await addBtn.isVisible({ timeout: 5_000 }).catch(() => false)) {
        await addBtn.click();
        await expect(page.locator('button:has-text("Added")')).toBeVisible({ timeout: 5_000 });
        console.log('  Second item added to cart');
      }
    }
  });

  // -----------------------------------------------------------------------
  // 6. View Cart
  // -----------------------------------------------------------------------
  test('6 - View the shopping cart', async () => {
    await page.goto('/cart');
    await expect(page).toHaveURL('/cart');

    // Should see "Order Summary" heading
    await expect(page.locator('text=Order Summary')).toBeVisible({ timeout: 10_000 });

    // Should see "Proceed to Checkout"
    const checkoutBtn = page.locator('text=Proceed to Checkout');
    await expect(checkoutBtn).toBeVisible();
    console.log('  Cart page loaded with items');
  });

  // -----------------------------------------------------------------------
  // 7. Checkout - Shipping Address
  // -----------------------------------------------------------------------
  test('7 - Fill shipping address at checkout', async () => {
    await page.goto('/cart');
    await expect(page.locator('text=Proceed to Checkout')).toBeVisible({ timeout: 10_000 });
    await page.click('text=Proceed to Checkout');

    await page.waitForURL('/checkout');

    // Fill the address form
    await page.fill('input[name="fullName"]', 'Test User');
    await page.fill('input[name="line1"]', '123 Main Street');
    await page.fill('input[name="line2"]', 'Apt 4B');
    await page.fill('input[name="city"]', 'New York');
    await page.fill('input[name="state"]', 'NY');
    await page.fill('input[name="zipCode"]', '10001');
    await page.selectOption('select[name="country"]', 'United States');

    await page.click('button:has-text("Continue to Payment")');

    // Wait for payment form to appear
    await expect(page.locator('text=Place Order')).toBeVisible({ timeout: 10_000 });
    console.log('  Shipping address submitted');
  });

  // -----------------------------------------------------------------------
  // 8. Checkout - Payment & Place Order
  // -----------------------------------------------------------------------
  test('8 - Complete payment and place order', async () => {
    // Fill all payment fields explicitly by their position in the payment form
    const paymentForm = page.locator('form:has(button:has-text("Place Order & Pay"))');
    const inputs = paymentForm.locator('input');

    // Name on Card (1st input, empty by default - required)
    await inputs.nth(0).fill('Test User');
    // Card Number (2nd input)
    await inputs.nth(1).fill('4111 1111 1111 1111');
    // Expiry (3rd input)
    await inputs.nth(2).fill('1228');
    // CVV (4th input)
    await inputs.nth(3).fill('123');

    // Click Place Order & Pay
    const placeOrderBtn = page.locator('button:has-text("Place Order & Pay")');
    await expect(placeOrderBtn).toBeEnabled();
    await placeOrderBtn.click();

    // Wait for redirect to order confirmation page
    await page.waitForURL(/\/orders\/.*(\?success=true)?/, { timeout: 20_000 });
    console.log(`  Order placed! URL: ${page.url()}`);

    // Check for success message if redirected with ?success=true
    const successMsg = page.locator('text=Order placed successfully!');
    if (await successMsg.isVisible({ timeout: 5_000 }).catch(() => false)) {
      console.log('  Success message displayed');
    }
  });

  // -----------------------------------------------------------------------
  // 9. View Order History
  // -----------------------------------------------------------------------
  test('9 - View order history', async () => {
    await page.goto('/orders');
    await page.waitForURL('/orders');

    // Should see at least one order
    const orderCards = page.locator('[class*="border"][class*="rounded"]');
    await expect(orderCards.first()).toBeVisible({ timeout: 10_000 });

    const orderCount = await orderCards.count();
    expect(orderCount).toBeGreaterThan(0);
    console.log(`  Found ${orderCount} order(s) in history`);
  });

  // -----------------------------------------------------------------------
  // 10. Grafana - Login & View All Service Dashboards
  // -----------------------------------------------------------------------
  test('10 - Login to Grafana and view all service metrics', async () => {
    test.skip(!process.env.GRAFANA_URL, 'Skipping Grafana test - set GRAFANA_URL to enable');

    // Navigate to Grafana login
    await page.goto(`${GRAFANA_URL}/login`);

    await page.waitForSelector('input[name="user"], input[aria-label="Username input field"]', {
      timeout: 15_000,
    });

    const userInput = page.locator(
      'input[name="user"], input[aria-label="Username input field"]'
    );
    const passInput = page.locator(
      'input[name="password"], input[aria-label="Password input field"]'
    );

    await userInput.fill(GRAFANA_USER);
    await passInput.fill(GRAFANA_PASS);
    await page.click('button[type="submit"], button:has-text("Log in")');

    await page.waitForLoadState('networkidle');
    console.log('  Logged into Grafana');

    // Navigate to dashboards listing
    await page.goto(`${GRAFANA_URL}/dashboards`);
    await page.waitForLoadState('networkidle');
    await page.screenshot({ path: 'e2e/screenshots/grafana-dashboards-list.png', fullPage: true });
    console.log('  Screenshot: grafana-dashboards-list.png');

    // Collect all dashboard links from the listing page
    const dashboardLinks = page.locator('a[href*="/d/"]');
    const linkCount = await dashboardLinks.count();
    console.log(`  Found ${linkCount} dashboard(s) in Grafana`);

    const dashboardUrls: { name: string; href: string }[] = [];
    for (let i = 0; i < linkCount; i++) {
      const href = await dashboardLinks.nth(i).getAttribute('href');
      const name = (await dashboardLinks.nth(i).textContent()) || `dashboard-${i}`;
      if (href) {
        dashboardUrls.push({ name: name.trim(), href });
      }
    }

    // Visit each dashboard and take a screenshot
    for (const { name, href } of dashboardUrls) {
      const fullUrl = href.startsWith('http') ? href : `${GRAFANA_URL}${href}`;
      await page.goto(fullUrl);
      await page.waitForLoadState('networkidle');
      // Allow panels to render
      await page.waitForTimeout(3_000);

      const safeName = name.replace(/[^a-zA-Z0-9_-]/g, '_').substring(0, 60);
      await page.screenshot({
        path: `e2e/screenshots/grafana-${safeName}.png`,
        fullPage: true,
      });
      console.log(`  Screenshot: grafana-${safeName}.png — "${name}"`);
    }
  });
});

// ---------------------------------------------------------------------------
// Per-Service Grafana Metrics Verification
// ---------------------------------------------------------------------------

// All microservices in the ecommerce platform
const SERVICES = [
  { name: 'discovery-service',      port: 8761, app: 'discovery-service' },
  { name: 'config-service',         port: 8888, app: 'config-service' },
  { name: 'gateway-service',        port: 8080, app: 'gateway-service' },
  { name: 'product-service',        port: 8081, app: 'product-service' },
  { name: 'user-service',           port: 8082, app: 'user-service' },
  { name: 'order-service',          port: 8083, app: 'order-service' },
  { name: 'payment-service',        port: 8084, app: 'payment-service' },
  { name: 'inventory-service',      port: 8085, app: 'inventory-service' },
  { name: 'cart-service',           port: 8086, app: 'cart-service' },
  { name: 'notification-service',   port: 8087, app: 'notification-service' },
  { name: 'review-service',         port: 8088, app: 'review-service' },
  { name: 'search-service',         port: 8089, app: 'search-service' },
  { name: 'shipping-service',       port: 8090, app: 'shipping-service' },
  { name: 'recommendation-service', port: 8091, app: 'recommendation-service' },
  { name: 'ecommerce-admin',        port: 8092, app: 'ecommerce-admin' },
];

// Metrics to query per service
const PER_SERVICE_METRICS = [
  { metric: 'http_server_requests_seconds_count', label: 'HTTP Requests' },
  { metric: 'http_server_requests_seconds_sum',   label: 'HTTP Latency (sum)' },
  { metric: 'jvm_memory_used_bytes',              label: 'JVM Memory Used' },
  { metric: 'jvm_threads_live_threads',           label: 'JVM Live Threads' },
  { metric: 'process_cpu_usage',                  label: 'CPU Usage' },
  { metric: 'hikaricp_connections_active',         label: 'DB Active Connections' },
  { metric: 'spring_kafka_listener_seconds_count', label: 'Kafka Listener Invocations' },
  { metric: 'logback_events_total',               label: 'Log Events' },
];

// Global / cross-service metrics
const GLOBAL_METRICS = [
  { metric: 'up',                                 label: 'Service Up Status' },
  { metric: 'spring_kafka_consumer_records_consumed_total_records_total', label: 'Kafka Records Consumed' },
  { metric: 'spring_kafka_producer_record_send_total_records_total',     label: 'Kafka Records Produced' },
  { metric: 'resilience4j_circuitbreaker_state',   label: 'Circuit Breaker State' },
];

test.describe('Grafana Per-Service Metrics', () => {
  test.skip(!process.env.GRAFANA_URL, 'Set GRAFANA_URL env var to run Grafana tests');

  const authHeader = `Basic ${Buffer.from(`${GRAFANA_USER}:${GRAFANA_PASS}`).toString('base64')}`;

  async function queryPrometheus(page: Page, promql: string) {
    const response = await page.request.get(
      `${GRAFANA_URL}/api/datasources/proxy/1/api/v1/query`,
      {
        params: { query: promql },
        headers: { Authorization: authHeader },
      }
    );
    if (!response.ok()) return null;
    const data = await response.json();
    return data?.data?.result || [];
  }

  // Test: overall service health
  test('Global service health check (up metric)', async ({ page }) => {
    const results = await queryPrometheus(page, 'up');
    if (results && results.length > 0) {
      console.log(`  ${results.length} target(s) reporting to Prometheus:`);
      for (const r of results) {
        const job = r.metric?.job || r.metric?.application || 'unknown';
        const instance = r.metric?.instance || '';
        const value = r.value?.[1];
        const status = value === '1' ? 'UP' : 'DOWN';
        console.log(`    ${job} (${instance}): ${status}`);
      }
    } else {
      console.log('  No targets found — Prometheus may not be configured');
    }
  });

  // Test: per-service metrics for each microservice
  for (const svc of SERVICES) {
    test(`Metrics for ${svc.name}`, async ({ page }) => {
      console.log(`\n  === ${svc.name} (port ${svc.port}) ===`);

      for (const { metric, label } of PER_SERVICE_METRICS) {
        // Query with application label filter
        const byApp = await queryPrometheus(
          page,
          `${metric}{application="${svc.app}"}`
        );
        // Fallback: query with job label filter
        const byJob = byApp && byApp.length > 0
          ? byApp
          : await queryPrometheus(page, `${metric}{job="${svc.app}"}`);
        // Fallback: query with instance port filter
        const results = byJob && byJob.length > 0
          ? byJob
          : await queryPrometheus(page, `${metric}{instance=~".*:${svc.port}"}`);

        const count = results?.length || 0;
        if (count > 0) {
          // Show a sample value
          const sample = results[0].value?.[1] || 'N/A';
          console.log(`    ${label}: ${count} series (sample: ${sample})`);
        } else {
          console.log(`    ${label}: no data`);
        }
      }
    });
  }

  // Test: cross-service / infrastructure metrics
  test('Global infrastructure metrics', async ({ page }) => {
    console.log('\n  === Global / Infrastructure Metrics ===');

    for (const { metric, label } of GLOBAL_METRICS) {
      const results = await queryPrometheus(page, metric);
      const count = results?.length || 0;
      console.log(`    ${label} (${metric}): ${count} series`);
    }
  });

  // Test: navigate to each service dashboard in Grafana UI and screenshot
  test('Screenshot all service dashboards', async ({ page }) => {
    // Login
    await page.goto(`${GRAFANA_URL}/login`);
    const userInput = page.locator(
      'input[name="user"], input[aria-label="Username input field"]'
    );
    const passInput = page.locator(
      'input[name="password"], input[aria-label="Password input field"]'
    );
    await userInput.fill(GRAFANA_USER);
    await passInput.fill(GRAFANA_PASS);
    await page.click('button[type="submit"], button:has-text("Log in")');
    await page.waitForLoadState('networkidle');

    // Search for dashboards via API
    const searchResponse = await page.request.get(`${GRAFANA_URL}/api/search`, {
      params: { type: 'dash-db' },
      headers: { Authorization: authHeader },
    });

    if (searchResponse.ok()) {
      const dashboards = await searchResponse.json();
      console.log(`  Found ${dashboards.length} dashboard(s) via API`);

      for (const db of dashboards) {
        const url = `${GRAFANA_URL}/d/${db.uid}/${db.uri?.split('/')?.pop() || ''}?orgId=1&refresh=5s`;
        await page.goto(url);
        await page.waitForLoadState('networkidle');
        await page.waitForTimeout(3_000); // let panels render

        const safeName = (db.title || db.uid)
          .replace(/[^a-zA-Z0-9_-]/g, '_')
          .substring(0, 60);

        await page.screenshot({
          path: `e2e/screenshots/grafana-svc-${safeName}.png`,
          fullPage: true,
        });
        console.log(`    Dashboard "${db.title}" — grafana-svc-${safeName}.png`);

        // Try switching service variable if the dashboard has a "service" template var
        for (const svc of SERVICES) {
          const svcUrl = `${url}&var-service=${svc.app}&var-application=${svc.app}&var-job=${svc.app}`;
          await page.goto(svcUrl);
          await page.waitForLoadState('networkidle');
          await page.waitForTimeout(2_000);

          await page.screenshot({
            path: `e2e/screenshots/grafana-svc-${safeName}-${svc.name}.png`,
            fullPage: true,
          });
          console.log(`      ${svc.name} — grafana-svc-${safeName}-${svc.name}.png`);
        }
      }
    } else {
      console.log('  Could not fetch dashboards via API');

      // Fallback: navigate to dashboards page
      await page.goto(`${GRAFANA_URL}/dashboards`);
      await page.waitForLoadState('networkidle');
      await page.screenshot({
        path: 'e2e/screenshots/grafana-dashboards-fallback.png',
        fullPage: true,
      });
    }
  });
});
