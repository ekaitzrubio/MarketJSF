package eredua;

import java.io.Serializable;

import businessLogic.BLFacade;
import domain.Seller;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Named;
import jdk.jfr.Name;

@SessionScoped
@Named("user")
public class UserBean implements Serializable {
	
	private String email;
	private String pass;
	private String name;
	
	private Seller currentSeller;
	
	private BLFacade facadeBL;
	
	
	public UserBean() {
		if (this.facadeBL == null) {
			this.facadeBL = FacadeBean.getBusinessLogic();
		}
	}
	
	
	public String login() {
        //System.out.println("Email and pass " + email + pass);

		currentSeller = facadeBL.login(email, pass);
		//System.out.println("The current seller is:"+ currentSeller);
		
		if (currentSeller != null) {
			return "aukeratu?faces-redirect=true";
		}
		
		return null;
	}
	
	public Seller register() {
		return facadeBL.register(email, pass);
	}


	public String getEmail() {
		return email;
	}


	public Seller getCurrentSeller() {
		return currentSeller;
	}


	public void setCurrentSeller(Seller currenSeller) {
		this.currentSeller = currenSeller;
	}


	public void setEmail(String email) {
		this.email = email;
	}


	public String getPass() {
		return pass;
	}


	public void setPass(String pass) {
		this.pass = pass;
	}


	public String getName() {
		return name;
	}


	public void setName(String name) {
		this.name = name;
	}


	public BLFacade getFacadeBL() {
		return facadeBL;
	}


	public void setFacadeBL(BLFacade facadeBL) {
		this.facadeBL = facadeBL;
	}
	
	
}
