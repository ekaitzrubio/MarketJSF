package dataAccess;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

import javax.imageio.ImageIO;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.persistence.TypedQuery;

import domain.Seller;
import domain.Sale;
import exceptions.FileNotUploadedException;
import exceptions.MustBeLaterThanTodayException;
import exceptions.ParamNullException;
import exceptions.SaleAlreadyExistException;

/**
 * It implements the data access to the objectDb database
 */
public class HibernateDataAccess  {
	private  EntityManager  db;
	private  EntityManagerFactory emf;
    private static final int baseSize = 160;

	private static final String basePath="src/main/resources/images/";


     public HibernateDataAccess()  {

    }

	
	
	/**
	 * This method  initializes the database with some products and sellers.
	 * This method is invoked by the business logic (constructor of BLFacadeImplementation) when the option "initialize" is declared in the tag dataBaseOpenMode of resources/config.xml file
	 */	
     
     
     
	public void initializeDB(){
		
		db.getTransaction().begin();

		try { 
			
			
			if (db.find(Seller.class,"seller1@gmail.com") != null) {
				db.getTransaction().commit();
				return;
			}
	       
		    //Create sellers 
			Seller seller1=new Seller("seller1@gmail.com","Aitor Fernandez", "a");
			Seller seller2=new Seller("seller22@gmail.com","Ane Gaztañaga", "a");
			Seller seller3=new Seller("seller3@gmail.com","Test Seller", "a");

			
			//Create products
			Date today = trimDate(new Date());
		
			
			seller1.addSale("futbol baloia", "oso polita, gutxi erabilita", 10, 2,  today, null);
			seller1.addSale("salomon mendiko botak", "44 zenbakia, 3 ateraldi",20,  2,  today, null);
			seller1.addSale("samsung 42\" telebista", "berria, erabili gabe", 175, 1,  today, null);


			seller2.addSale("imac 27", "7 urte, dena ondo dabil", 1, 200,today, null);
			seller2.addSale("iphone 17", "oso gutxi erabilita", 2, 400, today, null);
			seller2.addSale("orbea mendiko bizikleta", "29\" 10 urte, mantenua behar du", 3,225, today, null);
			seller2.addSale("polar kilor erlojua", "Vantage M, ondo dago", 3, 30, today, null);

			seller3.addSale("sukaldeko mahaia", "1.8*0.8, 4 aulkiekin. Prezio finkoa", 3,45, today, null);

			
			db.persist(seller1);
			db.persist(seller2);
			db.persist(seller3);

	
			db.getTransaction().commit();
			System.out.println("Db initialized");
		}
		catch (Exception e){
			e.printStackTrace();
		}
		
		if (db.getTransaction().isActive()) {
		    db.getTransaction().rollback();
		}
	}
	
	
	/**
	 * This method creates/adds a product to a seller
	 * 
	 * @param title of the product
	 * @param description of the product
	 * @param status 
	 * @param selling price
	 * @param category of a product
	 * @param publicationDate
	 * @return Product
 	 * @throws SaleAlreadyExistException if the same product already exists for the seller
	 * @throws ParamNullException 
	 */
	public Sale createSale(String title, String description, int status, float price,  Date pubDate, String sellerEmail, File file) throws  ParamNullException, MustBeLaterThanTodayException, SaleAlreadyExistException, ParamNullException {
		
		System.out.println(">> DataAccess: createSale=> title= "+title+" seller="+sellerEmail);
		if (title==null || description==null || pubDate==null || sellerEmail==null)
			throw new ParamNullException(ResourceBundle.getBundle("Etiquetas").getString("DataAccess.ParamNullException"));
		try {
			if(pubDate.before(trimDate(new Date()))) {
				throw new MustBeLaterThanTodayException(ResourceBundle.getBundle("Etiquetas").getString("DataAccess.ErrorSaleMustBeLaterThanToday"));
			}
			//if (file==null)
			//	throw new FileNotUploadedException(ResourceBundle.getBundle("Etiquetas").getString("DataAccess.ErrorFileNotUploadedException"));

			db.getTransaction().begin();
			
			Seller seller = db.find(Seller.class, sellerEmail);
			if (seller.doesSaleExists( title)) {
				db.getTransaction().commit();
				throw new SaleAlreadyExistException(ResourceBundle.getBundle("Etiquetas").getString("DataAccess.SaleAlreadyExist"));
			}

			Sale sale = seller.addSale(title, description, status, price, pubDate, file);

			db.getTransaction().commit();
			System.out.println("sale stored "+sale+ " "+seller);

			return sale;
		} catch (NullPointerException e) {
			db.getTransaction().commit();
			return null;
		}	
	}
	
	/**
	 * This method retrieves all the products that contain a desc text in a title
	 * 
	 * @param desc the text to search
	 * @return collection of products that contain desc in a title
	 */
	public List<Sale> getSales(String desc) {
		System.out.println(">> DataAccess: getProducts=> from= "+desc);

		List<Sale> res = new ArrayList<Sale>();	
		TypedQuery<Sale> query = db.createQuery("SELECT s FROM Sale s WHERE s.title LIKE ?1",Sale.class);   
		query.setParameter(1, "%"+desc+"%");
		
		List<Sale> sales = query.getResultList();
	 	 for (Sale sale:sales){
		   res.add(sale);
		  }
	 	return res;
	}
	
	/**
	 * This method retrieves the products that contain a desc text in a title and the publicationDate today or before
	 * 
	 * @param desc the text to search
	 * @return collection of products that contain desc in a title
	 */
	public List<Sale> getPublishedSales(String desc, Date pubDate) {
		System.out.println(">> DataAccess: getProducts=> from= "+desc);

		List<Sale> res = new ArrayList<Sale>();	
		TypedQuery<Sale> query = db.createQuery("SELECT s FROM Sale s WHERE s.title LIKE ?1 AND s.pubDate <=?2",Sale.class);   
		query.setParameter(1, "%"+desc+"%");
		query.setParameter(2,pubDate);
		
		List<Sale> sales = query.getResultList();
	 	 for (Sale sale:sales){
		   res.add(sale);
		  }
	 	return res;
	}
	
	public List<Sale> getSalesByDescription(String desc) {
	    System.out.println(">> DataAccess: getSalesByDescription => text= " + desc);

	    TypedQuery<Sale> query = db.createQuery(
	        "SELECT s FROM Sale s WHERE LOWER(s.description) LIKE LOWER(?1)",
	        Sale.class
	    );
	    query.setParameter(1, "%" + desc + "%");

	    return query.getResultList();
	}
	
	

	public BufferedImage getFile(String fileName) {
		File file=new File(basePath+fileName);
		BufferedImage targetImg=null;
		try {
             targetImg = rescale(ImageIO.read(file));
        } catch (IOException ex) {
            //Logger.getLogger(MainAppFrame.class.getName()).log(Level.SEVERE, null, ex);
        }
		return targetImg;

	}
	
	public BufferedImage rescale(BufferedImage originalImage)
    {
		System.out.println("rescale "+originalImage);
        BufferedImage resizedImage = new BufferedImage(baseSize, baseSize, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = resizedImage.createGraphics();
        g.drawImage(originalImage, 0, 0, baseSize, baseSize, null);
        g.dispose();
        return resizedImage;
    }
	
	
	public void open(){
		emf = Persistence.createEntityManagerFactory("iraunkortasuna");
		db=emf.createEntityManager();
	}

	public void close(){
		db.close();
		emf.close();
		System.out.println("DataAcess closed");
	}
	
	private Date trimDate(Date date) {
		Calendar cal = Calendar.getInstance();
		cal.setTime(date);
		cal.set(Calendar.HOUR_OF_DAY, 0);
		cal.set(Calendar.MINUTE, 0);
		cal.set(Calendar.SECOND, 0);
		cal.set(Calendar.MILLISECOND, 0);
		return cal.getTime();
	}
	
	
	public Seller registerSeller(String email, String name, String password) throws ParamNullException {
	    if (email == null || name == null || password == null || email.isBlank() || name.isBlank() || password.isBlank()) {
	        throw new ParamNullException("Posta, izena eta pasahitza ezin dira hutsik egon.");
	    }

	    db.getTransaction().begin();
	    
	    try {
	    	//Seller existitzen den konprobatzen dugu.
	        Seller existing = db.find(Seller.class, email);
	        if (existing != null) {
	            db.getTransaction().commit();
	            return null;
	        }
	        
	        //Ez bada existitzen sortu eta datu basean sartzen dugu.
	        Seller seller = new Seller(email, name, password);
	        db.persist(seller);
	        db.getTransaction().commit();
	        System.out.println("Seller registratua: " + email);
	        return seller;
	        
	    } catch (Exception e) {
	        if (db.getTransaction().isActive()) {
	            db.getTransaction().rollback();
	        }
	        e.printStackTrace();
	        return null;
	    }
	}
	
	public Seller loginSeller(String email, String password) throws ParamNullException {
	    if (email == null || password == null || email.isBlank() || password.isBlank()) {
	        throw new ParamNullException("Posta eta pasahitza ezin dira hutsik egon.");
	    }

	    try {
	        db.getTransaction().begin();
	        Seller seller = db.find(Seller.class, email);
	        db.getTransaction().commit();
	        
	        System.out.println("hibernate find seller " + seller);
	        
	        if (seller != null && password.equals(seller.getPass())) {
	            System.out.println("Login egokia: " + email);
	            return seller;
	        }
	        System.out.println("hibernate find seller in NULL " + seller);

	        return null;
	        
	    } catch (Exception e) {
	        if (db.getTransaction().isActive()) {
	            db.getTransaction().rollback();
	        }
	        e.printStackTrace();
	        return null;
	    }
	}
	
}
