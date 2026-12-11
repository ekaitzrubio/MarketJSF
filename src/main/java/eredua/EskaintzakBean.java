package eredua;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import javax.imageio.ImageIO;

import businessLogic.BLFacade;
import domain.Sale;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.Part;

@Named("eskaintza")
@ViewScoped
public class EskaintzakBean implements Serializable {

	private static final long serialVersionUID = 1L;

	private String izena;
	private String deskribapena;
	private float prezioa;
	private int egoera;
	private String data;
	private String email;
	private Part irudia;

	private BLFacade facadeBL;
	private List<Sale> eskaintzak = new ArrayList<>();
	private String bilaketa = "";
	private Sale hautatutakoEskaintza;

	@Inject
	private UserBean userBean;

	public EskaintzakBean() {
		facadeBL = FacadeBean.getBusinessLogic();
	}

	@PostConstruct
	public void init() {
		if (this.facadeBL == null) {
			this.facadeBL = FacadeBean.getBusinessLogic();
		}
	}

	private File prestatuIrudia() throws IOException, ServletException {
		Part part = this.irudia;
		if (part == null) {
			FacesContext facesContext = FacesContext.getCurrentInstance();
			HttpServletRequest request = (HttpServletRequest) facesContext.getExternalContext().getRequest();
			part = request.getPart("argazkia");
		}

		if (part == null || part.getSize() == 0
				|| part.getSubmittedFileName() == null || part.getSubmittedFileName().isBlank()) {
			return null;
		}

		Path karpeta = Paths.get("src", "main", "resources", "images");
		Files.createDirectories(karpeta);

		Path behinBehinekoa = Files.createTempFile(karpeta, "market-irudia-", ".png");

		try (InputStream input = part.getInputStream()) {
			Files.copy(input, behinBehinekoa, StandardCopyOption.REPLACE_EXISTING);

			File file = behinBehinekoa.toFile();
			if (ImageIO.read(file) == null) {
				Files.deleteIfExists(behinBehinekoa);
				throw new IOException("Fitxategia ez da baliozko irudi bat.");
			}

			return file;
		} catch (IOException e) {
			Files.deleteIfExists(behinBehinekoa);
			throw e;
		}
	}

	public String getProduktuarenIrudia() {
		if (hautatutakoEskaintza == null || hautatutakoEskaintza.getFile() == null
				|| hautatutakoEskaintza.getFile().isBlank()) {
			return null;
		}

		Path karpeta = Paths.get("src", "main", "resources", "images").toAbsolutePath().normalize();
		Path fitxategia = karpeta.resolve(hautatutakoEskaintza.getFile()).normalize();

		if (!fitxategia.startsWith(karpeta) || !Files.isRegularFile(fitxategia)) {
			return null;
		}

		try {
			byte[] edukia = Files.readAllBytes(fitxategia);
			return "data:image/png;base64," + Base64.getEncoder().encodeToString(edukia);
		} catch (IOException e) {
			e.printStackTrace();
			return null;
		}
	}

	public void sortuEskaintza() {
		try {
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
			Date dataObj = trimDate(sdf.parse(data));
			File fitxategia = prestatuIrudia();

			String sellerEmail = (userBean != null && userBean.getCurrentSeller() != null)
					? userBean.getCurrentSeller().getEmail()
					: this.email;

			Sale sale = facadeBL.createSale(izena, deskribapena, egoera, prezioa, dataObj, sellerEmail, fitxategia);

			if (sale != null) {
				System.out.println("Eskaintza modu egokian sortu da");
				FacesContext.getCurrentInstance().addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_INFO, "Eskaintza ondo sortu da!", null));
			} else {
				System.out.println("Eskaintza ez da sortu");
				FacesContext.getCurrentInstance().addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_ERROR,
								"Ezin izan da eskaintza sortu. Begiratu datuak (adib. emaila).", null));
			}

		} catch (Exception e) {
			e.printStackTrace();
			String mezuErrotua = (e instanceof ParseException) ? "Data ez da baliozkoa."
					: (e instanceof IOException || e instanceof ServletException) ? "Errorea argazkia igotzean."
							: e.getMessage();

			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, mezuErrotua, null));
		}
	}

	public List<Sale> kontsultatuEskaintza() {
		System.out.println("bilatu");
		return this.eskaintzak = this.facadeBL.getSales(bilaketa);
	}
	
	public List<Sale> deskribapena() {
		System.out.println("deskribapenaren bidez bilatu");
		return this.eskaintzak = this.facadeBL.getSalesByDescription(bilaketa);
	}	

	public String getIzena() {
		return izena;
	}

	public void setIzena(String izena) {
		this.izena = izena;
	}

	public String getDeskribapena() {
		return deskribapena;
	}

	public void setDeskribapena(String deskribapena) {
		this.deskribapena = deskribapena;
	}

	public float getPrezioa() {
		return prezioa;
	}

	public void setPrezioa(float prezioa) {
		this.prezioa = prezioa;
	}

	public int getEgoera() {
		return egoera;
	}

	public void setEgoera(int egoera) {
		this.egoera = egoera;
	}

	public String getData() {
		return data;
	}

	public void setData(String data) {
		this.data = data;
	}

	public Part getIrudia() {
		return irudia;
	}

	public void setIrudia(Part irudia) {
		this.irudia = irudia;
	}

	public List<Sale> getEskaintzak() {
		return eskaintzak;
	}

	public void setEskaintzak(List<Sale> eskaintzak) {
		this.eskaintzak = eskaintzak;
	}

	public String getBilaketa() {
		return bilaketa;
	}

	public void setBilaketa(String bilaketa) {
		this.bilaketa = bilaketa;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public BLFacade getFacadeBL() {
		return facadeBL;
	}

	public void setFacadeBL(BLFacade facadeBL) {
		this.facadeBL = facadeBL;
	}

	public void ikusiXehetasunak(Sale sale) {
		this.hautatutakoEskaintza = sale;
	}

	public void itxiXehetasunak() {
		this.hautatutakoEskaintza = null;
	}

	public Sale getHautatutakoEskaintza() {
		return hautatutakoEskaintza;
	}

	public void setHautatutakoEskaintza(Sale hautatutakoEskaintza) {
		this.hautatutakoEskaintza = hautatutakoEskaintza;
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
}