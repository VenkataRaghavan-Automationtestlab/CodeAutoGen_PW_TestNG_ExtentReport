package com.demo.sauce.listeners;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.demo.sauce.base.ExtentManager;
import com.demo.sauce.tests.BaseTest;
import com.microsoft.playwright.Page;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ExtentTestNGListener implements ITestListener {

  private final ExtentReports extent = ExtentManager.getInstance();

  private String capture(Page page, String name){
    try {
      String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS"));
      String path = "target/screenshots/" + name + "_" + ts + ".png";
      page.screenshot(new Page.ScreenshotOptions().setPath(Paths.get(path)).setFullPage(true));
      return path;
    } catch (Exception e) {
      return null;
    }
  }

  @Override public void onTestStart(ITestResult result) {}

  @Override public void onTestSuccess(ITestResult result) {
    ExtentTest test = BaseTest.getTest();
    if (test != null) test.pass("Passed: " + result.getName());
  }

  @Override public void onTestFailure(ITestResult result) {
    ExtentTest test = BaseTest.getTest();
    Page page = BaseTest.getPage();
    if (test != null && page != null) {
      String ss = capture(page, result.getName());
      try {
        test.fail(result.getThrowable(),
            MediaEntityBuilder.createScreenCaptureFromPath(ss).build());
      } catch (Exception ex) {
        test.fail(result.getThrowable());
      }
    }
  }

  @Override public void onTestSkipped(ITestResult result) {
    ExtentTest test = BaseTest.getTest();
    if (test != null) test.skip("Skipped: " + result.getName());
  }

  @Override public void onFinish(ITestContext context) {
    extent.flush();
  }
}
