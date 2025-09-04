package com.demo.sauce.pages.util;

import com.microsoft.playwright.*;
import com.aventstack.extentreports.ExtentTest;
import com.demo.sauce.base.BaseActions;
import com.demo.sauce.pages.InventoryPage;

public class InventoryPageUtil extends BaseActions {
  private final Page page;
  private final InventoryPage po;

  public InventoryPageUtil(Page page, ExtentTest test){ super(test); this.page = page; this.po = new InventoryPage(page, test); }

  public InventoryPage po(){ return po; }

  public int countProducts(){ return count(page, po.products(), "Products"); }
  public void clickFirstProducts(){ if (countProducts()>0) clickItem(page, po.products(), 0, "Products"); }
  public java.util.List<String> allProductsTexts(){ return texts(page, po.products(), "Products"); }
  public void typeIntoPageTitle(String value){ fill(page, po.pageTitle(), value, "PageTitle"); }
}
