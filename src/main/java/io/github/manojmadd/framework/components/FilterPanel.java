package io.github.manojmadd.framework.components;

import io.github.manojmadd.framework.pages.base.BasePage;
import io.github.manojmadd.framework.utils.WaitUtils;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

/**
 * Left-hand filters: sort, price slider, category tree, brands. Category and brand checkboxes carry
 * data-test values built from database ids that change on every data reset, so they are located by
 * their visible label instead.
 */
public class FilterPanel extends BasePage {

  private static final By SORT = dataTest("sort");
  private static final By CATEGORY_INPUTS = dataTestStartsWith("category-");
  private static final By BRAND_INPUTS = dataTestStartsWith("brand-");
  private static final By ECO_FRIENDLY = dataTest("eco-friendly-filter");
  private static final By PRICE_SLIDER = By.cssSelector("ngx-slider");
  private static final By SLIDER_MIN_HANDLE = By.cssSelector("ngx-slider .ngx-slider-pointer-min");
  private static final By SLIDER_MAX_HANDLE = By.cssSelector("ngx-slider .ngx-slider-pointer-max");

  private static By checkboxByLabel(String prefix, String label) {
    // <label><input data-test="category-..."> Hammer </label>
    return By.xpath(
        "//label[normalize-space()='"
            + label
            + "']/input[starts-with(@data-test,'"
            + prefix
            + "')]");
  }

  public enum Sort {
    NAME_ASC("Name (A - Z)"),
    NAME_DESC("Name (Z - A)"),
    PRICE_DESC("Price (High - Low)"),
    PRICE_ASC("Price (Low - High)");

    public final String label;

    Sort(String label) {
      this.label = label;
    }
  }

  public FilterPanel sortBy(Sort sort) {
    new org.openqa.selenium.support.ui.Select(find(SORT)).selectByVisibleText(sort.label);
    return this;
  }

  public FilterPanel toggleCategory(String label) {
    scrollIntoView(checkboxByLabel("category-", label));
    click(checkboxByLabel("category-", label));
    return this;
  }

  public FilterPanel toggleBrand(String label) {
    scrollIntoView(checkboxByLabel("brand-", label));
    click(checkboxByLabel("brand-", label));
    return this;
  }

  public boolean isCategoryChecked(String label) {
    return WaitUtils.present(driver, checkboxByLabel("category-", label)).isSelected();
  }

  public List<String> categoryLabels() {
    return findAll(CATEGORY_INPUTS).stream()
        .map(i -> i.findElement(By.xpath("..")).getText().trim())
        .toList();
  }

  public List<String> brandLabels() {
    return findAll(BRAND_INPUTS).stream()
        .map(i -> i.findElement(By.xpath("..")).getText().trim())
        .toList();
  }

  public FilterPanel toggleEcoFriendly() {
    click(ECO_FRIENDLY);
    return this;
  }

  /** Drags the max handle left by a fraction of the slider width (0.0 .. 1.0). */
  public FilterPanel dragMaxPriceLeft(double fraction) {
    WebElement slider = find(PRICE_SLIDER);
    WebElement handle = find(SLIDER_MAX_HANDLE);
    int offset = (int) Math.round(-slider.getSize().getWidth() * fraction);
    new org.openqa.selenium.interactions.Actions(driver)
        .clickAndHold(handle)
        .moveByOffset(offset, 0)
        .release()
        .perform();
    return this;
  }

  public FilterPanel dragMinPriceRight(double fraction) {
    WebElement slider = find(PRICE_SLIDER);
    WebElement handle = find(SLIDER_MIN_HANDLE);
    int offset = (int) Math.round(slider.getSize().getWidth() * fraction);
    new org.openqa.selenium.interactions.Actions(driver)
        .clickAndHold(handle)
        .moveByOffset(offset, 0)
        .release()
        .perform();
    return this;
  }

  public String sliderMaxValue() {
    return attribute(SLIDER_MAX_HANDLE, "aria-valuenow");
  }

  public String sliderMinValue() {
    return attribute(SLIDER_MIN_HANDLE, "aria-valuenow");
  }
}
