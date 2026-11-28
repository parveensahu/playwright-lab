package com.learn.qa.labs;

import com.microsoft.playwright.*;

public class ActionsLab {
    public static void main(String[] args) {
        try (Playwright playwright = Playwright.create()) {
            Browser browser = playwright.chromium().launch(
                    new BrowserType.LaunchOptions().setHeadless(false).setSlowMo(500));
            Page page = browser.newContext().newPage();

            // ---------- Part 1: auto-wait ----------
            // The Pay button is DISABLED for 3 seconds. We click immediately, with no wait code.
            page.setContent("""
                <button id='go' disabled>Pay</button>
                <p id='msg'></p>
                <script>
                  setTimeout(() => document.getElementById('go').disabled = false, 3000);
                  document.getElementById('go').onclick =
                      () => document.getElementById('msg').textContent = 'Paid!';
                </script>
                """);
            long start = System.currentTimeMillis();
            page.locator("#go").click();
            System.out.println("Click succeeded after " + (System.currentTimeMillis() - start) + " ms");
            System.out.println("Message: " + page.locator("#msg").innerText());

            // ---------- Part 2: common actions ----------
            page.setContent("""
                <input id='name' placeholder='Name'>
                <input id='search' placeholder='Search'>
                <label><input type='checkbox' id='agree'> Agree</label>
                <select id='city'>
                  <option value='blr'>Bengaluru</option>
                  <option value='del'>Delhi</option>
                </select>
                <div id='hover' onmouseover="this.textContent='hovered'">hover me</div>
                <p id='key'></p>
                <script>
                  document.getElementById('search').onkeydown =
                      e => document.getElementById('key').textContent = e.key;
                </script>
                """);

            page.locator("#name").fill("Parveen");                       // sets the value at once
            page.locator("#search").pressSequentially("playwright",       // types key by key
                    new Locator.PressSequentiallyOptions().setDelay(100));
            page.locator("#search").press("Enter");                       // a single key
            page.locator("#agree").check();                               // safe even if already checked
            page.locator("#city").selectOption("del");                    // choose by value or label
            page.locator("#hover").hover();

            System.out.println("Name value:    " + page.locator("#name").inputValue());
            System.out.println("Checked:       " + page.locator("#agree").isChecked());
            System.out.println("City value:    " + page.locator("#city").inputValue());
            System.out.println("Last key:      " + page.locator("#key").innerText());
            System.out.println("Hover text:    " + page.locator("#hover").innerText());

            // ---------- Part 3: what a timeout looks like ----------
            try {
                page.locator("#does-not-exist").click(new Locator.ClickOptions().setTimeout(2000));
            } catch (TimeoutError e) {
                System.out.println("Timeout error (first lines):");
                System.out.println(e.getMessage().lines().limit(3).toList());
            }

            browser.close();
        }
    }
}