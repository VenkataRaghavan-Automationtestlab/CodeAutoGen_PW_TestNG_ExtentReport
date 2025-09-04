package com.demo.sauce.pages;

import com.microsoft.playwright.*;
import com.aventstack.extentreports.ExtentTest;
import com.demo.sauce.base.BasePage;

public class LoginPage extends BasePage {
	public LoginPage(Page page, ExtentTest test) {
		super(page, test);
	}

	public void goTo() {
		page.navigate("https://www.saucedemo.com/v1/");
	}

	public Locator username() {
		return page.locator("xpath=//input[@id='user-name']");
	}

	public void clickUsername() {
		actions.click(page, username(), "Username");
	}

	public void fillUsername(String value) {
		actions.fill(page, username(), value, "Username");
	}

	public String textOfUsername() {
		return actions.text(page, username(), "Username");
	}

	public boolean isUsernameVisible() {
		return actions.visible(page, username(), "Username");
	}

	public void waitForUsernameVisible(long timeoutMs) {
		actions.waitVisible(page, username(), timeoutMs, "Username");
	}

	public Locator password() {
		return page.locator("xpath=//input[@id='password']");
	}

	public void clickPassword() {
		actions.click(page, password(), "Password");
	}

	public void fillPassword(String value) {
		actions.fill(page, password(), value, "Password");
	}

	public String textOfPassword() {
		return actions.text(page, password(), "Password");
	}

	public boolean isPasswordVisible() {
		return actions.visible(page, password(), "Password");
	}

	public void waitForPasswordVisible(long timeoutMs) {
		actions.waitVisible(page, password(), timeoutMs, "Password");
	}

	public Locator loginButton() {
		return page.locator("xpath=//input[@id='login-button']");
	}

	public void clickLoginButton() {
		actions.click(page, loginButton(), "LoginButton");
	}

	public boolean isLoginButtonVisible() {
		return actions.visible(page, loginButton(), "LoginButton");
	}

	public void waitForLoginButtonVisible(long timeoutMs) {
		actions.waitVisible(page, loginButton(), timeoutMs, "LoginButton");
	}

	public Locator errorMessage() {
		return page.locator(
				"xpath=//div[contains(@class,'error') or contains(@class,'error-message') or contains(@class,'error-message-container')]//h3");
	}

	public void clickErrorMessage() {
		actions.click(page, errorMessage(), "ErrorMessage");
	}

	public void fillErrorMessage(String value) {
		actions.fill(page, errorMessage(), value, "ErrorMessage");
	}

	public String textOfErrorMessage() {
		return actions.text(page, errorMessage(), "ErrorMessage");
	}

	public boolean isErrorMessageVisible() {
		return actions.visible(page, errorMessage(), "ErrorMessage");
	}

	public void waitForErrorMessageVisible(long timeoutMs) {
		actions.waitVisible(page, errorMessage(), timeoutMs, "ErrorMessage");
	}

}
