package com.tools;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class UiGenerator {

	public static void main(String[] args) throws Exception {
		String jsonPath = args.length > 0 ? args[0] : "src/main/resources/ui-map.json";
		String outRoot = args.length > 1 ? args[1] : "src/main/java";

		ObjectMapper mapper = new ObjectMapper();
		mapper.configure(JsonParser.Feature.ALLOW_COMMENTS, true);
		JsonNode root = mapper.readTree(new File(jsonPath));

		Iterator<String> pageNames = root.fieldNames();
		while (pageNames.hasNext()) {
			String pageName = pageNames.next();
			JsonNode pageNode = root.get(pageName);
			if (!pageNode.isObject())
				continue;

			String pkg = get(pageNode, "_package", "com.generated.pages");
			String url = get(pageNode, "_url", null);

			List<Element> elements = new ArrayList<>();
			for (JsonNode el : pageNode.withArray("elements")) {
				elements.add(new Element(req(el, "name"), req(el, "xpath"),
						get(el, "type", "generic").toLowerCase(Locale.ROOT)));
			}

			// 1) Page Object (extends BasePage with ExtentTest)
			String poContent = renderPageObject(pkg, pageName, url, elements);
			Path poPath = writeJava(outRoot, pkg, pageName + ".java", poContent);

			// 2) Utility class (wraps PO, takes Page + ExtentTest)
			String utilName = pageName + "Util";
			String utilContent = renderUtility(pkg, pageName, utilName, elements);
			Path utilPath = writeJava(outRoot, pkg + ".util", utilName + ".java", utilContent);

			// 3) Test class (stub)
			String testPkg = pkg + ".tests";
			String testName = pageName + "Test";
			String testContent = renderTest(testPkg, pkg, pageName, utilName);
			Path testPath = writeJava(outRoot, testPkg, testName + ".java", testContent);

			System.out.printf("Generated:%n  %s%n  %s%n  %s%n", poPath, utilPath, testPath);
		}
	}

	static class Element {
		final String name, xpath, type;

		Element(String n, String x, String t) {
			name = n;
			xpath = x;
			type = t;
		}
	}

	static String renderPageObject(String pkg, String pageName, String url, List<Element> elements) {
		String cls = pageName;
		StringBuilder sb = new StringBuilder();
		sb.append("package ").append(pkg).append(";\n\n").append("import com.microsoft.playwright.*;\n")
				.append("import com.aventstack.extentreports.ExtentTest;\n")
				.append("import com.demo.sauce.base.BasePage;\n").append("import java.util.*;\n\n")
				.append("public class ").append(cls).append(" extends BasePage {\n").append("  public ").append(cls)
				.append("(Page page, ExtentTest test){ super(page, test); }\n\n");
		if (url != null && !url.isBlank()) {
			sb.append("  public void goTo(){ page.navigate(\"").append(url).append("\"); }\n\n");
		}
		for (Element e : elements) {
			String base = safe(e.name);
			String methodSuffix = cap(base);
			String locatorExpr = "page.locator(\"xpath=" + escape(e.xpath) + "\")";
			String step = methodSuffix;

			sb.append("  public Locator ").append(base).append("(){ return ").append(locatorExpr).append("; }\n");

			switch (e.type) {
			case "button":
				sb.append("  public void click").append(methodSuffix).append("(){ actions.click(page, ").append(base)
						.append("(), \"").append(step).append("\"); }\n").append("  public boolean is")
						.append(methodSuffix).append("Visible(){ return actions.visible(page, ").append(base)
						.append("(), \"").append(step).append("\"); }\n").append("  public void waitFor")
						.append(methodSuffix).append("Visible(long timeoutMs){ actions.waitVisible(page, ").append(base)
						.append("(), timeoutMs, \"").append(step).append("\"); }\n");
				break;

			case "generic":
				sb.append("  public void click").append(methodSuffix).append("(){ actions.click(page, ").append(base)
						.append("(), \"").append(step).append("\"); }\n").append("  public void fill")
						.append(methodSuffix).append("(String value){ actions.fill(page, ").append(base)
						.append("(), value, \"").append(step).append("\"); }\n").append("  public String textOf")
						.append(methodSuffix).append("(){ return actions.text(page, ").append(base).append("(), \"")
						.append(step).append("\"); }\n").append("  public boolean is").append(methodSuffix)
						.append("Visible(){ return actions.visible(page, ").append(base).append("(), \"").append(step)
						.append("\"); }\n").append("  public void waitFor").append(methodSuffix)
						.append("Visible(long timeoutMs){ actions.waitVisible(page, ").append(base)
						.append("(), timeoutMs, \"").append(step).append("\"); }\n");
				break;

			case "list":
				sb.append("  public int count").append(methodSuffix).append("(){ return actions.count(page, ")
						.append(base).append("(), \"").append(step).append("\"); }\n").append("  public Locator ")
						.append(base).append("Item(int index){ return actions.item(").append(base)
						.append("(), index); }\n").append("  public String textOf").append(methodSuffix)
						.append("Item(int index){ return actions.textItem(page, ").append(base).append("(), index, \"")
						.append(step).append("\"); }\n").append("  public java.util.List<String> textsOf")
						.append(methodSuffix).append("(){ return actions.texts(page, ").append(base).append("(), \"")
						.append(step).append("\"); }\n").append("  public void click").append(methodSuffix)
						.append("Item(int index){ actions.clickItem(page, ").append(base).append("(), index, \"")
						.append(step).append("\"); }\n");
				break;
			default:
				sb.append("  public void click").append(methodSuffix).append("(){ actions.click(page, ").append(base)
						.append("(), \"").append(step).append("\"); }\n");
			}
			sb.append("\n");
		}
		sb.append("}\n");
		return sb.toString();
	}

	static String renderUtility(String pkg, String pageName, String utilName, List<Element> elements) {
		String poFqn = pkg + "." + pageName;
		StringBuilder sb = new StringBuilder();
		sb.append("package ").append(pkg).append(".util;\n\n").append("import com.microsoft.playwright.*;\n")
				.append("import com.aventstack.extentreports.ExtentTest;\n")
				.append("import com.demo.sauce.base.BaseActions;\n").append("import ").append(poFqn).append(";\n")
				.append("import java.util.*;\n\n").append("public class ").append(utilName)
				.append(" extends BaseActions {\n").append("  private final Page page;\n").append("  private final ")
				.append(pageName).append(" po;\n\n").append("  public ").append(utilName)
				.append("(Page page, ExtentTest test){ super(test); this.page = page; this.po = new ").append(pageName)
				.append("(page, test); }\n\n").append("  public ").append(pageName).append(" po(){ return po; }\n\n");
		for (Element e : elements) {
			String base = safe(e.name);
			String suf = cap(base);
			switch (e.type) {
			case "button":
				sb.append("  public void click").append(suf).append("(){ click(page, po.").append(base).append("(), \"")
						.append(suf).append("\"); }\n");
				break;
			case "generic":
				sb.append("  public void typeInto").append(suf).append("(String value){ fill(page, po.").append(base)
						.append("(), value, \"").append(suf).append("\"); }\n");
				break;
			case "list":
				sb.append("  public int count").append(suf).append("(){ return count(page, po.").append(base)
						.append("(), \"").append(suf).append("\"); }\n").append("  public void clickFirst").append(suf)
						.append("(){ if (count").append(suf).append("()>0) clickItem(page, po.").append(base)
						.append("(), 0, \"").append(suf).append("\"); }\n")
						.append("  public java.util.List<String> all").append(suf)
						.append("Texts(){ return texts(page, po.").append(base).append("(), \"").append(suf)
						.append("\"); }\n");
				break;
			}
		}
		sb.append("}\n");
		return sb.toString();
	}

	static String renderTest(String testPkg, String poPkg, String pageName, String utilName) {
		String utilFqn = poPkg + ".util." + utilName;
		StringBuilder sb = new StringBuilder();
		sb.append("package ").append(testPkg).append(";\n\n").append("import com.microsoft.playwright.*;\n")
				.append("import com.aventstack.extentreports.ExtentReports;\n")
				.append("import com.aventstack.extentreports.ExtentTest;\n")
				.append("import com.demo.sauce.base.ExtentManager;\n").append("import ").append(utilFqn).append(";\n\n")
				.append("public class ").append(pageName).append("Test {\n")
				.append("  public static void main(String[] args){\n")
				.append("    ExtentReports extent = ExtentManager.getInstance();\n")
				.append("    ExtentTest test = extent.createTest(\"").append(pageName).append(" Test\");\n")
				.append("    try (Playwright pw = Playwright.create()){\n")
				.append("      Browser browser = pw.chromium().launch(new BrowserType.LaunchOptions().setHeadless(false));\n")
				.append("      Page page = browser.newPage();\n").append("      ").append(utilName)
				.append(" util = new ").append(utilName).append("(page, test);\n")
				.append("      // Example: extend this test per your JSON definitions\n")
				.append("    } finally { extent.flush(); }\n").append("  }\n").append("}\n");
		return sb.toString();
	}

	static String get(JsonNode n, String k, String def) {
		return n.has(k) ? n.get(k).asText() : def;
	}

	static String req(JsonNode n, String k) {
		if (!n.has(k))
			throw new IllegalArgumentException("Missing required key: " + k + " in " + n);
		return n.get(k).asText();
	}

	static Path writeJava(String outRoot, String pkg, String fileName, String content) throws IOException {
		Path dir = Paths.get(outRoot, pkg.replace('.', '/'));
		Files.createDirectories(dir);
		Path file = dir.resolve(fileName);
		Files.write(file, content.getBytes(StandardCharsets.UTF_8), StandardOpenOption.CREATE,
				StandardOpenOption.TRUNCATE_EXISTING);
		return file;
	}

	static String safe(String s) {
		String t = s.replaceAll("[^A-Za-z0-9_]", "_");
		if (t.isEmpty() || Character.isDigit(t.charAt(0)))
			t = "_" + t;
		return t;
	}

	static String cap(String s) {
		return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
	}

	static String escape(String s) {
		return s.replace("\\", "\\\\").replace("\"", "\\\"");
	}
}
