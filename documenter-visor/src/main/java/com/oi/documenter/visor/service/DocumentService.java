package com.oi.documenter.visor.service;

import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import com.amazonaws.auth.AWSStaticCredentialsProvider;
import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.s3.model.GeneratePresignedUrlRequest;
import com.amazonaws.services.s3.model.GetObjectMetadataRequest;
import com.amazonaws.services.s3.model.ObjectMetadata;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.oi.documenter.visor.dto.ViewerDataDTO;
import com.oi.documenter.visor.dto.BranchDTO;
import com.oi.documenter.visor.dto.BranchReqDTO;
import com.oi.documenter.visor.dto.DocumentFindReqDTO;
import com.oi.documenter.visor.dto.DocumentFindRespDTO;
import com.oi.documenter.visor.dto.DocumentFoundDTO;
import com.oi.documenter.visor.dto.FilterUserDTO;
import com.oi.documenter.visor.dto.OfficeDTO;
import com.oi.documenter.visor.dto.OfficeReqDTO;
import com.oi.documenter.visor.dto.OfficeResDTO;
import com.oi.documenter.visor.dto.UsersReqDTO;
import com.oi.documenter.visor.dto.UsersResDTO;
import com.oi.documenter.visor.entities.Branch;
import com.oi.documenter.visor.entities.Document;
import com.oi.documenter.visor.entities.User;
import com.oi.documenter.visor.repo.BranchRepo;
import com.oi.documenter.visor.repo.DocumentRepo;
import com.oi.documenter.visor.repo.UserRepo;

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3AsyncClient;
import software.amazon.awssdk.transfer.s3.S3TransferManager;
import software.amazon.awssdk.transfer.s3.model.CompletedFileDownload;
import software.amazon.awssdk.transfer.s3.model.DownloadFileRequest;
import software.amazon.awssdk.transfer.s3.model.FileDownload;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DocumentService {
	private static final Logger LOG = LoggerFactory.getLogger(DocumentService.class);
	
	@Value("${aws.access}")
	private String awsAccessKey;
	
	@Value("${aws.secret}")
	private String awsSecretKey;

	@Value("${aws.bucket}")
	private String awsBucket;

	@Value("${aws.link.expiration}")
	private String linkExpiration;

	@Value("${aws.region.id}")
	private String regionAws;

	@Value("${documenter.path}")
	private String pathViewer;	
	
	private DocumentRepo documentRepo;
	
	private BranchRepo branchRepo;
	
	private UserRepo userRepo;
	
	private PasswordEncoder passEncoder;
	
	private ResourceLoader resourceLoader;
	
	public DocumentService(DocumentRepo documentRepo, BranchRepo branchRepo, UserRepo userRepo, PasswordEncoder passEncoder, ResourceLoader resourceLoader) {
		this.documentRepo = documentRepo;
		this.branchRepo = branchRepo;
		this.userRepo = userRepo;
		this.passEncoder = passEncoder;
		this.resourceLoader = resourceLoader;
	}

	public boolean deleteUsers(Long id) {
		boolean r = false;
		userRepo.deleteById(id);
		r = true;
		return r;
	}
	
	public UsersResDTO updateUsers(UsersReqDTO req) {
		UsersResDTO res = null;
		User u = userRepo.findById(req.getId()).orElse(null);
		
		if(u != null) {
			u.setName(req.getName());
			u.setLastName(req.getLastName());
			u.setUserName(req.getUserName());
			Timestamp timeNow = Timestamp.from(Instant.now());
			u.setUpdatedName(timeNow);
			u.setPassword(passEncoder.encode( req.getPassword() ) );
			u = userRepo.save(u);
			
			res = new UsersResDTO();
			res.setId(u.getId());
			res.setName(u.getName());
			res.setLastName(u.getLastName());
			res.setUserName(u.getUserName());
		}
		return res;
	}

	public List<UsersResDTO> findUsers(FilterUserDTO req) {
		List<UsersResDTO> lst = new ArrayList<>();
		List<User> lstUsr = new ArrayList<>(); 
		User u = null;
		switch(req.getType()) {
			case 1:
				u = userRepo.findById(req.getId()).orElse(null);
				lstUsr.add(u);
				break;
			case 2:
				u = userRepo.findByUserName(req.getUserName()).orElse(null);
				lstUsr.add(u);
				break;
			default:
				lstUsr = userRepo.findAll();
				break;
		}
		for(User o: lstUsr) {
			if(o != null) {
				UsersResDTO r = new UsersResDTO();
				r.setId(o.getId());
				r.setName(o.getName());
				r.setLastName(o.getLastName());
				r.setUserName(o.getUserName());
				lst.add(r);
			}
		}
		return lst;
	}
	
	public List<BranchDTO> findBranch(BranchReqDTO req) {
		List<BranchDTO> lst = new ArrayList<>();
		List<OfficeDTO> lstOf = null;
		OfficeResDTO data = req.getSource() == 0 ? getOfficeFromJson() : getListOffice();
		if(data != null) {
			switch(req.getType()) {
				case 1:
					lstOf = Arrays.asList(data.getTbResultado())
															.stream()
															.filter( ob -> ob.getDescripcion().contains( req.getDescription() ) )
															.collect( Collectors.toList() );
					break;
				case 2:
					lstOf = Arrays.asList(data.getTbResultado())
															.stream()
															.filter( ob -> ob.getIdentificador().equals( req.getOffice() ) )
															.collect( Collectors.toList() );					
					break;
				default:
					lstOf = Arrays.asList(data.getTbResultado());
					break;
			}
			for(OfficeDTO o: lstOf ) {
				BranchDTO b = new BranchDTO();
				b.setOffice( o.getIdentificador() );
				b.setDescription( o.getDescripcion() );
				lst.add(b);
			}
		}
		return lst;
	}

	public OfficeResDTO getOfficeFromJson() {
		OfficeResDTO res = null;
        try {
            Resource resource = resourceLoader.getResource("classpath:offices.json");
            ObjectMapper mapper = new ObjectMapper();
            res = mapper.readValue(resource.getInputStream(), OfficeResDTO.class);
            return res;
        } catch (Exception e) {
            System.err.println("Error al obtener el producto desde JSON: " + e.getMessage());
            return null;
        }
    }
	
	private OfficeResDTO getListOffice() {
		OfficeResDTO res = null;
		RestTemplate restTemplate = new RestTemplate();
		String USERNAME = "PI_CONNECTQIND";
		String PASSWORD = "IndPI.2109";
		String BASE_URL = "http://gemnwpiq.michoacan.gob.mx:51000/RESTAdapter/catalogos";

        // 2. Preparar encabezados HTTP para autenticación básica y tipo de contenido
        HttpHeaders headers = new HttpHeaders();
        // Construir la cadena de autenticación "username:password" y codificarla en Base64
        String authHeader = USERNAME + ":" + PASSWORD;
        byte[] encodedAuth = Base64.getEncoder().encode(authHeader.getBytes(StandardCharsets.US_ASCII));
        String authHeaderValue = "Basic " + new String(encodedAuth);
        headers.set("Authorization", authHeaderValue);
        headers.set("Content-Type", "application/json"); // Indicamos que el cuerpo es JSON
        headers.set("Accept", "application/json");       // Indicamos que aceptamos respuesta JSON

        // 3. Crear el objeto que enviaremos en el cuerpo de la solicitud POST
        OfficeReqDTO req = new OfficeReqDTO();
        req.setCATALOGO("OFICINA");
        String strReq = "{\"CATALOGO\":\"OFICINA\"}";

        // 4. Crear HttpEntity: combina los datos del cuerpo con los encabezados
        HttpEntity<String> requestEntity = new HttpEntity<>(strReq, headers);

        // 5. Realizar la solicitud POST
        try {
            LOG.info("Enviando POST a: " + BASE_URL + "/crear con usuario: " + USERNAME);
            
            
            
            ResponseEntity<String> response = restTemplate.exchange(
                BASE_URL,        // URL completa del endpoint
                HttpMethod.POST,             // Método HTTP
                requestEntity,               // Objeto HttpEntity con cuerpo y encabezados
                String.class                 // Tipo esperado de la respuesta
            );

            // 6. Manejar la respuesta
            if (response.getStatusCode() == HttpStatus.OK) {
            	LOG.info("Solicitud POST exitosa!");
            	LOG.info("Código de estado: " + response.getStatusCode());
            	LOG.info("Cuerpo de la respuesta: " + response.getBody());
            	//res = response.getBody();
                //LOG.info(res.toString());
                String r = response.getBody();
                LOG.info(r);
                ObjectMapper mapper = new ObjectMapper();

                res = mapper.readValue(r, OfficeResDTO.class);
                
            } else {
            	LOG.info("Error en la solicitud POST. Código de estado: " + response.getStatusCode());
            }

        } catch (HttpClientErrorException e) {
            // Capturar errores específicos del cliente, como 401 Unauthorized o 403 Forbidden
        	LOG.info("Error del cliente HTTP: " + e.getStatusCode() + " - " + e.getResponseBodyAsString());
        	LOG.info("Mensaje de error: " + e.getMessage());
        } catch (Exception e) {
            // Capturar otros errores
        	LOG.info("Error inesperado al realizar la solicitud POST: " + e.getMessage());
        }
        return res;
	}
	
	public List<BranchDTO> findBranchInt(BranchReqDTO req) {
		List<BranchDTO> res = new ArrayList<>();
		String value = "";
		List<Branch> lst = null;
		switch(req.getType()) {
			case 1:
				value = req.getDescription();
				lst = branchRepo.findByDescriptionContaining(value);
				break;
			case 2:
				value = req.getOffice();
				lst = branchRepo.findByOffice(value);
				break;
			default:
				value = req.getDescription();
				lst = branchRepo.findAll();
				break;
		}
	
		for(Branch b: lst) {
			BranchDTO o = new BranchDTO();
			o.setDescription(b.getDescription());
			o.setOffice(b.getOffice());
			o.setId(b.getId());
			res.add(o);
		}
		
		return res;
	}
	
	public DocumentFindRespDTO findDocument(DocumentFindReqDTO req) {
		DocumentFindRespDTO res = new DocumentFindRespDTO();
		String value = "";
		List<Document> lst = null;
		
		switch(req.getTypeFilter()) {
			case 1:
				value = req.getYear() + "/";
				lst = documentRepo.findByRouteStartingWith(value);
				//lst = documentRepo.findByRouteContaining(value);
			break;
			case 2:
				value = "/" + req.getMonth() + "/";
				lst = documentRepo.findByRouteContaining(value);
			break;
			case 3:
				value = "/" + req.getFullDate() + "/";
				lst = documentRepo.findByRouteContaining(value);
			break;
			case 4:
				value = "/" + req.getBranch() + "/";
				lst = documentRepo.findByRouteContaining(value);
			break;
			case 5:
				value = req.getType();
				lst = documentRepo.findByTypeContaining(value);
			break;
			case 6:
				value = "/" + req.getMethodPay() + "/";
				lst = documentRepo.findByMethodPaymentContaining(value);
			break;
			case 7:
				value = req.getName();
				lst = documentRepo.findByNameContaining(value);
			break;

		}
		res = getData(lst);
		
		return res;
	}
	
	private DocumentFindRespDTO getData(List<Document> lst) {
		DocumentFindRespDTO res = new DocumentFindRespDTO();
		List<DocumentFoundDTO> l = new ArrayList<>();
		//anulaciones
		for(Document d: lst) {
			DocumentFoundDTO df = new DocumentFoundDTO();
			String [] data = d.getRoute().split("[/]");
			
			df.setName(d.getName());
			df.setType(d.getType());
			df.setMethodPay(d.getMethodPayment());
			
			df.setYear(data[0]);
			df.setMonth(data[1]);
			df.setFullDate(data[2]);
			df.setBranch(data[3]);
			df.setStation(data[4]);
			//df.setLink( generateLink(d, d.getIdReference()) );
			df.setLink( generateInternalLink(d) );
			//ViewerDataDTO view64 = getViewerData(d.getRoute() + "/" + d.getName(), true);
			df.setData64( "" );
			
			l.add(df);
			
		}
		
		res.setListDocuments(l);
		res.setResult(true);
		
		return res;
	}

	private String generateLink(Document req, String eTag) {
		String result = "";
		long expiration = Long.valueOf(linkExpiration) * 60000;
		

        String s3Key = req.getRoute() + "/" + req.getName();
        
        BasicAWSCredentials credentials = new BasicAWSCredentials(awsAccessKey, awsSecretKey);
        AmazonS3 s3 = AmazonS3ClientBuilder.standard()
        									.withCredentials( new AWSStaticCredentialsProvider(credentials) )
        									.withRegion(regionAws)
        									.build();
        
        try {
	        GetObjectMetadataRequest request = new GetObjectMetadataRequest(awsBucket, s3Key);
	        ObjectMetadata metadata = s3.getObjectMetadata(request);
	        LOG.info("etag generada, {}", eTag);
	        LOG.info("etag obtenida, {}", metadata.getETag());
	        if(metadata.getETag().equals(eTag)) {
	        	Date exp = new Date( System.currentTimeMillis() + expiration );
	        	GeneratePresignedUrlRequest urlReq = new GeneratePresignedUrlRequest(awsBucket, s3Key)
	        																		.withMethod( com.amazonaws.HttpMethod.GET )
	        																		.withExpiration(exp);
	        	URL url = s3.generatePresignedUrl(urlReq);
	        	result = url.toString();
	        }else {
	        	result = "Error al obtener link, no existe eTag...";
	        }
        } catch(Exception e) {
        	LOG.error("Error al obtener el link: {}", e.getMessage());
        	result = "Error al obtener el link...";
        }
		return result;
	}

	public ViewerDataDTO getViewerData(String data, boolean isB64) {
		ViewerDataDTO response = null;
		//String key = "2025/02/23.02.2025/011/09/Ingreso/40153636313.pdf";
		String key = isB64 ? data : new String( Base64.getDecoder().decode( data.getBytes() ) );
		LOG.info("archivo a descargar: {}", key);
		String [] dataArr = key.split("[/]");
		Path tempPath = null;
        AwsBasicCredentials credentials = AwsBasicCredentials.create(
                awsAccessKey, 
                awsSecretKey
        );

        S3AsyncClient client = regionAws.equals("us-east-1") ?
        					   S3AsyncClient.builder()
        									.region(Region.US_EAST_1)
        									.credentialsProvider(StaticCredentialsProvider.create(credentials))
        									.build() :
        			           S3AsyncClient.builder()
   	        								.region(Region.US_EAST_2)
   	        								.credentialsProvider(StaticCredentialsProvider.create(credentials))
   	        								.build();
        S3TransferManager transfer = S3TransferManager.builder().s3Client(client).build();

		try {

	        tempPath = Files.createTempFile("s3Download", ".tmp");
	        DownloadFileRequest request = DownloadFileRequest.builder()
	        												 .destination(tempPath)
	        												 .getObjectRequest( b -> b.bucket(awsBucket).key( key ) )
	        												 .build();
	        FileDownload download = transfer.downloadFile(request);
	        CompletedFileDownload compDownload = download.completionFuture().get();
	        if( compDownload.response().sdkHttpResponse().isSuccessful() ) {
	        	LOG.info("file downloaded successfully");
	        	byte[] fileContent = FileUtils.readFileToByteArray( tempPath.toFile() );
	        	InputStream is = isB64 ? null : new ByteArrayInputStream(fileContent);
	        	String data64 = isB64 ? Base64.getEncoder().encodeToString(fileContent) : null;
	        	response = new ViewerDataDTO();
	        	response.setData(is);
	        	response.setName( dataArr[ dataArr.length - 1 ] );
	        	response.setDataB64(data64);
	        }
		}catch(Exception e) {
			LOG.error("Error on get document: {}", e.getMessage());
		}finally {
			try {
				Files.deleteIfExists(tempPath);
				
				transfer.close();
				client.close();
			}catch(Exception e) {
				LOG.error("Error to delete temp file:", e.getMessage());
			}
		}
		return response;
	}
	
	private String generateInternalLink(Document req) {
		String result = "";
        String s3Key = req.getRoute() + "/" + req.getName();

        try {
        	result = new String( Base64.getEncoder().encode( s3Key.getBytes() ) );
        	result = pathViewer + result;
        } catch(Exception e) {
        	LOG.error("Error al obtener el link interno: {}", e.getMessage());
        	result = "Error al obtener el link interno...";
        }
		return result;
	}

}
