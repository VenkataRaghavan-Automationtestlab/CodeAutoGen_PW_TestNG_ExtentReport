package com.demo.sauce.tests;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.demo.sauce.base.ExtentManager;
import com.demo.sauce.base.BaseBrowser;
import com.microsoft.playwright.Page;
import org.testng.annotations.*;

import java.lang.reflect.Method;

public class BaseTest {

  private static final ThreadLocal<BaseBrowser> BROWSER_TL = new ThreadLocal<>();
  private static final ThreadLocal<Page> PAGE_TL = new ThreadLocal<>();
  private static final ThreadLocal<ExtentTest> TEST_TL = new ThreadLocal<>();

  protected ExtentReports extent;

  @BeforeSuite(alwaysRun = true)
  public void initExtent(){
    extent = ExtentManager.getInstance();
  }

  @BeforeMethod(alwaysRun = true)
  public void setUp(Method method){
    ExtentTest test = extent.createTest(method.getName());
    TEST_TL.set(test);

    BaseBrowser bb = new BaseBrowser(false);
    BROWSER_TL.set(bb);
    PAGE_TL.set(bb.page());
  }

  @AfterMethod(alwaysRun = true)
  public void tearDown(){
    BaseBrowser bb = BROWSER_TL.get();
    if (bb != null) {
      try { bb.close(); } catch (Exception ignored) {}
      BROWSER_TL.remove();
    }
    PAGE_TL.remove();
    TEST_TL.remove();
  }

  @AfterSuite(alwaysRun = true)
  public void flushExtent(){
    if (extent != null) extent.flush();
  }

  // Accessors for listeners/tests
  public static Page getPage(){ return PAGE_TL.get(); }
  public static ExtentTest getTest(){ return TEST_TL.get(); }
}
