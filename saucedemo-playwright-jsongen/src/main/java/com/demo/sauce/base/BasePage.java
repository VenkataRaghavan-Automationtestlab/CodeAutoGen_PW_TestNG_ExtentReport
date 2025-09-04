package com.demo.sauce.base;

import com.aventstack.extentreports.ExtentTest;
import com.microsoft.playwright.Page;

public abstract class BasePage {
  protected final Page page;
  protected final BaseActions actions;

  protected BasePage(Page page, ExtentTest test){
    this.page = page;
    this.actions = new BaseActions(test);
  }

  public Page page(){ return page; }
  public BaseActions actions(){ return actions; }
}
