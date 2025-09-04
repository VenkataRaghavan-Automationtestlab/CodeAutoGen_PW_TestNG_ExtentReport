package com.demo.sauce.tests;

import com.demo.sauce.pages.LoginPage;
import com.demo.sauce.pages.InventoryPage;
import com.demo.sauce.pages.util.LoginPageUtil;
import com.demo.sauce.pages.util.InventoryPageUtil;
import com.microsoft.playwright.Page;
import org.testng.Assert;
import org.testng.annotations.*;

public class LoginFlowTest extends BaseTest {

	@DataProvider(name = "loginData")
	public Object[][] loginData() {
		return new Object[][] { { "standard_user", "secret_sauce", "success" },
				{ "locked_out_user", "secret_sauce", "locked" }, { "standard_user", "wrong_password", "error" } };
	}

	@Test(dataProvider = "loginData")
	public void validateLogin(String user, String pass, String expected) {
		Page page = getPage();
		LoginPage loginPo = new LoginPage(page, getTest());
		InventoryPage invPo = new InventoryPage(page, getTest());
		LoginPageUtil login = new LoginPageUtil(page, getTest());
		InventoryPageUtil inventory = new InventoryPageUtil(page, getTest());

		loginPo.goTo();

		login.typeIntoUsername(user);
		login.typeIntoPassword(pass);
		login.clickLoginButton();

		switch (expected) {
		case "success":
			page.waitForURL("**/inventory.html");
			Assert.assertTrue(page.url().contains("/inventory.html"), "Should navigate to inventory.html");
			Assert.assertTrue(invPo.isPageTitleVisible(), "Products title visible");
			Assert.assertTrue(inventory.countProducts() > 0, "Products should be listed");
			break;

		case "locked":
			String errLocked = loginPo.textOfErrorMessage();
			Assert.assertTrue(errLocked != null && errLocked.toLowerCase().contains("locked"),
					"Expected locked out message");
			break;

		case "error":
			String err = loginPo.textOfErrorMessage();
			Assert.assertTrue(
					err != null && (err.toLowerCase().contains("do not match")
							|| err.toLowerCase().contains("username and password")),
					"Expected generic username/password mismatch message");
			break;
		}
	}
}
