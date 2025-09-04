package com.demo.sauce.pages;

import com.microsoft.playwright.*;
import com.aventstack.extentreports.ExtentTest;
import com.demo.sauce.base.BasePage;

public class InventoryPage extends BasePage {
  public InventoryPage(Page page, ExtentTest test){ super(page, test); }

  public Locator products(){ return page.locator("xpath=//div[contains(@class,'inventory_list')]//div[contains(@class,'inventory_item')]"); }
  public int countProducts(){ return actions.count(page, products(), "Products"); }
  public Locator productsItem(int index){ return actions.item(products(), index); }
  public String textOfProductsItem(int index){ return actions.textItem(page, products(), index, "Products"); }
  public java.util.List<String> textsOfProducts(){ return actions.texts(page, products(), "Products"); }
  public void clickProductsItem(int index){ actions.clickItem(page, products(), index, "Products"); }

  public Locator pageTitle(){ return page.locator("xpath=//*[normalize-space(text())='Products' or contains(@class,'product_label')]"); }
  public void clickPageTitle(){ actions.click(page, pageTitle(), "PageTitle"); }
  public void fillPageTitle(String value){ actions.fill(page, pageTitle(), value, "PageTitle"); }
  public String textOfPageTitle(){ return actions.text(page, pageTitle(), "PageTitle"); }
  public boolean isPageTitleVisible(){ return actions.visible(page, pageTitle(), "PageTitle"); }
  public void waitForPageTitleVisible(long timeoutMs){ actions.waitVisible(page, pageTitle(), timeoutMs, "PageTitle"); }

}
