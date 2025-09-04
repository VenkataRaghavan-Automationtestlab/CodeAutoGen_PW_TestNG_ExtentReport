package com.demo.sauce.base;

import com.microsoft.playwright.*;

public class BaseBrowser implements AutoCloseable {
  private final Playwright playwright;
  private final Browser browser;
  private final BrowserContext context;
  private final Page page;

  public BaseBrowser(boolean headless) {
    this.playwright = Playwright.create();
    this.browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(headless));
    this.context = browser.newContext();
    this.page = context.newPage();
  }

  public Page page() { return page; }
  public BrowserContext context() { return context; }
  public Browser browser() { return browser; }
  public Playwright playwright() { return playwright; }

  @Override
  public void close() {
    try { context.close(); } catch (Exception ignored) {}
    try { browser.close(); } catch (Exception ignored) {}
    try { playwright.close(); } catch (Exception ignored) {}
  }
}
