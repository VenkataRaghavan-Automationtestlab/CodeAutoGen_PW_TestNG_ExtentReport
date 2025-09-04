package com.demo.sauce.pages.tests;

import com.microsoft.playwright.*;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.demo.sauce.base.ExtentManager;
import com.demo.sauce.pages.util.LoginPageUtil;

public class LoginPageTest {
	@SuppressWarnings("unused")
	public static void main(String[] args) {
		ExtentReports extent = ExtentManager.getInstance();
		ExtentTest test = extent.createTest("LoginPage Test");
		try (Playwright pw = Playwright.create()) {
			Browser browser = pw.chromium()
					.launch(new BrowserType.LaunchOptions().setHeadless(false));
			Page page = browser.newPage();
			LoginPageUtil util = new LoginPageUtil(page, test);
			// Example: extend this test per your JSON definitions
		} finally {
			extent.flush();
		}
	}
}
