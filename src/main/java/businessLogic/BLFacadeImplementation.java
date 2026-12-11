package businessLogic;
import java.io.File;
import java.util.Date;
import java.util.List;


import dataAccess.HibernateDataAccess;
import domain.Sale;
import domain.Seller;
import exceptions.FileNotUploadedException;
import exceptions.MustBeLaterThanTodayException;
import exceptions.ParamNullException;
import exceptions.SaleAlreadyExistException;

import java.awt.image.BufferedImage;
import java.awt.Image;
import javax.imageio.ImageIO;
import java.io.IOException;


/**
 * It implements the business logic as a web service.
 */

public class BLFacadeImplementation  implements BLFacade {
	 private static final int baseSize = 160;

		private static final String basePath="src/main/resources/images/";
		HibernateDataAccess dbManager;

	public BLFacadeImplementation()  {		
		System.out.println("Creating BLFacadeImplementation instance");
		dbManager=new HibernateDataAccess();	
		dbManager.initializeDB();
	}
	
    public BLFacadeImplementation(HibernateDataAccess da)  {
		System.out.println("Creating BLFacadeImplementation instance with HibernateDataAccess parameter");
		dbManager=da;		
	}
    

	/**
	 * {@inheritDoc}
	 */
   
	public Sale createSale(String title, String description,int status, float price, Date pubDate, String sellerEmail, File file) throws  ParamNullException, MustBeLaterThanTodayException, SaleAlreadyExistException {
		dbManager.open();
		Sale product=dbManager.createSale(title, description, status, price, pubDate, sellerEmail, file);		
		dbManager.close();
		return product;
   };
	
   /**
    * {@inheritDoc}
    */
	 
	public List<Sale> getSales(String desc){
		dbManager.open();
		List<Sale>  rides=dbManager.getSales(desc);
		dbManager.close();
		return rides;
	}
	
	
	public List<Sale> getSalesByDescription(String desc){
		dbManager.open();
		List<Sale>  rides=dbManager.getSalesByDescription(desc);
		dbManager.close();
		return rides;
	}
	
	
	
	/**
	    * {@inheritDoc}
	    */
		 
		public List<Sale> getPublishedSales(String desc, Date pubDate) {
			dbManager.open();
			List<Sale>  rides=dbManager.getPublishedSales(desc,pubDate);
			dbManager.close();
			return rides;
		}
	/**
	    * {@inheritDoc}
	    */
	 public BufferedImage getFile(String fileName) {
		return dbManager.getFile(fileName);
	}

    
	public void close() {
		HibernateDataAccess dB4oManager=new HibernateDataAccess();
		dB4oManager.close();

	}

	/**
	 * {@inheritDoc}
	 */
    	
	 public void initializeBD(){
    	dbManager.open();
		dbManager.initializeDB();
		dbManager.close();
	}
    /**
	 * {@inheritDoc}
	 */
     public Image downloadImage(String imageName) {
        File image = new File(basePath+imageName);
        try {
            return ImageIO.read(image);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

	@Override
	public Seller login(String email, String pass) {
		
		dbManager.open();
		
		Seller seller = null;
		
		try {
	        //System.out.println("Email and pass " + email + pass);

			seller = dbManager.loginSeller(email, pass);
			//System.out.println("facade selle" + seller);
		} catch (ParamNullException e) {
			e.printStackTrace();
		}
		
		dbManager.close();
		
		return seller;
		
		
	}

	@Override
	public Seller register(String email, String pass) {
	    dbManager.open();
	    Seller seller = null;
	    try {
	        seller = dbManager.registerSeller(email, email, pass);
	    } catch (ParamNullException e) {
	        e.printStackTrace();
	    } finally {
	        dbManager.close();
	    }
	    return seller; 
	}

    
}

