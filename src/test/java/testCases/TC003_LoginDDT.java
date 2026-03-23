package testCases;

import org.testng.Assert;
import org.testng.annotations.Test;

import pageObjects.HomePage;
import pageObjects.LoginPage;
import pageObjects.MyAccountPage;
import testBase.BaseClass;
import utilities.DataProviders;

	public class TC003_LoginDDT  extends BaseClass {
		
		@Test(dataProvider="LoginData", dataProviderClass=DataProviders.class)
		public void verify_loginDDT(String email, String pwd, String exp) 
		{
			logger.info("*******Starting TC003_LoginDDT **********");
			
			try
			{
				//Homepage
				HomePage hp = new HomePage(driver);
				hp.clickMyAccount();
				hp.clickLogin();
				
				//Loginpage
				LoginPage lp = new LoginPage(driver);
				lp.setEmail(email);
				lp.setPassword((pwd));
				lp.clickLogin();
				
				//Myaccount
				MyAccountPage macc = new MyAccountPage(driver);
				boolean targetPage = macc.isMyAccountExists();
			
			
			if(exp.equalsIgnoreCase("Valid"))
			{
				if(targetPage==true)
				{
					macc.clickLogout();
					Assert.assertTrue(true);
				}
				else
				{
					Assert.assertTrue(false);
				}
			}
			
			if(exp.equalsIgnoreCase("Invalid"))
			{
				if(targetPage==true)
				{
					macc.clickLogout();
					Assert.assertTrue(false);
					
				}
				
				else
				{
					Assert.assertTrue(true);
				}
			}
			
		}catch(Exception e)
			{
				Assert.fail();
			}
			logger.info("*******Starting TC003_LoginDDT **********");
			
			
	}


}
