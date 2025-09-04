package com.demo.sauce.pages.util;

import com.microsoft.playwright.*;
import com.aventstack.extentreports.ExtentTest;
import com.demo.sauce.base.BaseActions;
import com.demo.sauce.pages.LoginPage;

public class LoginPageUtil extends BaseActions {
	private final Page page;
	private final LoginPage po;

	public LoginPageUtil(Page page, ExtentTest test) {
		super(test);
		this.page = page;
		this.po = new LoginPage(page, test);
	}

	public LoginPage po() {
		return po;
	}

	public void typeIntoUsername(String value) {
		fill(page, po.username(), value, "Username");
	}

	public void typeIntoPassword(String value) {
		fill(page, po.password(), value, "Password");
	}

	public void clickLoginButton() {
		click(page, po.loginButton(), "LoginButton");
	}

	public void typeIntoErrorMessage(String value) {
		fill(page, po.errorMessage(), value, "ErrorMessage");
	}
}
