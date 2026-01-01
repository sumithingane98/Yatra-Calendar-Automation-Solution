package com.yatra.automation;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class YatraAutomationScript {

	public static void main(String[] args) throws InterruptedException {

		ChromeOptions chromeOptions = new ChromeOptions();
		chromeOptions.addArguments("--disable-notifications");
		WebDriver driver = new ChromeDriver(chromeOptions);
		driver.manage().window().maximize();
		driver.get("https://www.yatra.com/");

		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

		// close the login pop up
		By loginPopUpLocator = By.xpath("(//img[@alt=\"cross\"])[1]");
		WebElement loginPopUpButton = wait.until(ExpectedConditions.elementToBeClickable(loginPopUpLocator));
		loginPopUpButton.click();

		// click on departure date
		By departureDateButtonLocator = By.xpath("//div[@aria-label=\"Departure Date inputbox\" and @role=\"button\"] ");
		WebElement departureDateButton = wait.until(ExpectedConditions.elementToBeClickable(departureDateButtonLocator));
		departureDateButton.click();
		
		// locate the current & next month 
		WebElement currentMonthWebElement = selectTheMonthFromCalendar(wait, 0);
		WebElement nexttMonthWebElement = selectTheMonthFromCalendar(wait, 1);
		
		// capture the lowest price for current & next month 
		String lowestPriceForCurrentMonth = getLowestPrice(currentMonthWebElement);
		String lowestPriceForNextMonth = getLowestPrice(nexttMonthWebElement);
		
		// Using split get the only price
		String current = lowestPriceForCurrentMonth.split("Rs")[1];
		String next = lowestPriceForNextMonth.split("Rs")[1];
		
		// convert to int
		int currentMonth = Integer.parseInt(current);
		int nextMonth = Integer.parseInt(next);
		
		// validations
		if(currentMonth < nextMonth) {
			System.out.println("The is lowest price for the two months is: "+lowestPriceForCurrentMonth);
		} else if (currentMonth > nextMonth) {
			System.out.println("The lowest price for the two months is: "+lowestPriceForNextMonth);
		}else {
			System.out.println("Price is same for the both months -> "+lowestPriceForCurrentMonth+" & "+ lowestPriceForNextMonth);
		}
	}

	public static WebElement selectTheMonthFromCalendar(WebDriverWait wait, int index) {
		By calendarMonthLocator = By.xpath("//div[@class=\"react-datepicker__month-container\"]");
		List<WebElement> calendarMonthList = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(calendarMonthLocator));
		WebElement monthCalendarWebElement = calendarMonthList.get(index);
		return monthCalendarWebElement;
	}

	private static String getLowestPrice(WebElement currentCalendarMonth) {
		By priceLocator = By.xpath(".//span[contains(@class,\"custom-day-content\")]");
		List<WebElement> currentMonthPriceList = currentCalendarMonth.findElements(priceLocator);

		int lowestPrice = Integer.MAX_VALUE;
		WebElement priceElement = null;

		for (WebElement currentMonthPrice : currentMonthPriceList) {
			String priceString = currentMonthPrice.getText();
			if (priceString.length() > 0) {
				priceString = priceString.replace("₹", "").replace(",", "");
				int priceInt = Integer.parseInt(priceString);
				if (priceInt < lowestPrice) {
					lowestPrice = priceInt;
					priceElement = currentMonthPrice;
				}
			}
		}
		WebElement dateElement = priceElement.findElement(By.xpath(".//..//.."));
		String result = dateElement.getAttribute("aria-label") + "---Price is Rs" + lowestPrice;
		return result;
	}

}
