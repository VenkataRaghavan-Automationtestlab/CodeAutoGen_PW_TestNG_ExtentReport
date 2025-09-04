package com.demo.sauce.base;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.microsoft.playwright.*;
import com.microsoft.playwright.options.WaitForSelectorState;

import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class BaseActions {

  private final ExtentTest test;

  public BaseActions(ExtentTest test) {
    this.test = test;
  }

  private String screenshot(Page page, String stepName) {
    try {
      String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS"));
      String path = "target/screenshots/" + stepName + "_" + ts + ".png";
      page.screenshot(new Page.ScreenshotOptions().setPath(Paths.get(path)).setFullPage(true));
      return path;
    } catch (Exception e) {
      return null;
    }
  }

  // ======= Element actions with logging =======
  public void click(Page page, Locator loc, String stepName){
    loc.click();
    String ss = screenshot(page, stepName);
    if (test != null && ss != null) {
      try { test.info("Clicked: " + stepName, MediaEntityBuilder.createScreenCaptureFromPath(ss).build()); } catch (Exception ignored) {}
    }
  }

  public void fill(Page page, Locator loc, String value, String stepName){
    loc.fill(value);
    String ss = screenshot(page, stepName);
    if (test != null && ss != null) {
      try { test.info("Filled '" + stepName + "' with: " + value, MediaEntityBuilder.createScreenCaptureFromPath(ss).build()); } catch (Exception ignored) {}
    }
  }

  public String text(Page page, Locator loc, String stepName){
    String txt = loc.textContent();
    String ss = screenshot(page, stepName);
    if (test != null && ss != null) {
      try { test.info("Text from " + stepName + " = " + txt, MediaEntityBuilder.createScreenCaptureFromPath(ss).build()); } catch (Exception ignored) {}
    }
    return txt;
  }

  public boolean visible(Page page, Locator loc, String stepName){
    boolean v = loc.isVisible();
    String ss = screenshot(page, stepName);
    if (test != null && ss != null) {
      try { test.info("Visible(" + stepName + ") = " + v, MediaEntityBuilder.createScreenCaptureFromPath(ss).build()); } catch (Exception ignored) {}
    }
    return v;
  }

  public void waitVisible(Page page, Locator loc, long timeoutMs, String stepName){
    loc.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(timeoutMs));
    String ss = screenshot(page, stepName);
    if (test != null && ss != null) {
      try { test.info("Waited visible: " + stepName, MediaEntityBuilder.createScreenCaptureFromPath(ss).build()); } catch (Exception ignored) {}
    }
  }

  // ======= List helpers with logging =======
  public int count(Page page, Locator list, String stepName){
    int c = list.count();
    String ss = screenshot(page, stepName);
    if (test != null && ss != null) {
      try { test.info("Count " + stepName + " = " + c, MediaEntityBuilder.createScreenCaptureFromPath(ss).build()); } catch (Exception ignored) {}
    }
    return c;
  }

  public Locator item(Locator list, int index){ return list.nth(index); }

  public void clickItem(Page page, Locator list, int index, String stepName){
    list.nth(index).click();
    String ss = screenshot(page, stepName);
    if (test != null && ss != null) {
      try { test.info("Clicked item[" + index + "] in " + stepName, MediaEntityBuilder.createScreenCaptureFromPath(ss).build()); } catch (Exception ignored) {}
    }
  }

  public String textItem(Page page, Locator list, int index, String stepName){
    String txt = list.nth(index).textContent();
    String ss = screenshot(page, stepName);
    if (test != null && ss != null) {
      try { test.info("Text item[" + index + "] in " + stepName + " = " + txt, MediaEntityBuilder.createScreenCaptureFromPath(ss).build()); } catch (Exception ignored) {}
    }
    return txt;
  }

  public List<String> texts(Page page, Locator list, String stepName){
    int n = list.count();
    List<String> out = new ArrayList<>();
    for (int i = 0; i < n; i++) out.add(list.nth(i).textContent());
    String ss = screenshot(page, stepName);
    if (test != null && ss != null) {
      try { test.info("Texts of " + stepName + " = " + out, MediaEntityBuilder.createScreenCaptureFromPath(ss).build()); } catch (Exception ignored) {}
    }
    return out;
  }

  // ======= Convenience overloads (no logging metadata) =======
  public int count(Locator list){ return list.count(); }
  public void clickItem(Locator list, int index){ list.nth(index).click(); }
  public String textItem(Locator list, int index){ return list.nth(index).textContent(); }
  public List<String> texts(Locator list){
    int n = list.count();
    List<String> out = new ArrayList<>();
    for (int i = 0; i < n; i++) out.add(list.nth(i).textContent());
    return out;
  }
}
