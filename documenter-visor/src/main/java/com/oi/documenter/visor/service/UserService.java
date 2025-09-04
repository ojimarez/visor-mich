package com.oi.documenter.visor.service;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.oi.documenter.visor.dto.BranchDTO;
import com.oi.documenter.visor.dto.OfficeDTO;
import com.oi.documenter.visor.dto.OfficeResDTO;
import com.oi.documenter.visor.dto.UserReqDTO;
import com.oi.documenter.visor.dto.UserRespDTO;
import com.oi.documenter.visor.dto.ValidateRespDTO;
import com.oi.documenter.visor.entities.Branch;
import com.oi.documenter.visor.entities.Rol;
import com.oi.documenter.visor.entities.User;
import com.oi.documenter.visor.entities.UserBranch;
import com.oi.documenter.visor.repo.BranchRepo;
import com.oi.documenter.visor.repo.RolRepo;
import com.oi.documenter.visor.repo.UserBranchRepo;
import com.oi.documenter.visor.repo.UserRepo;

@Service
public class UserService {
	private final UserRepo userRepo;
	private final PasswordEncoder passEncoder;
	private final UserBranchRepo userBranchRepo;
	private final RolRepo rolRepo;
	private final BranchRepo branchRepo;
	private ResourceLoader resourceLoader;

	public UserService(UserRepo userRepo, PasswordEncoder passEncoder, UserBranchRepo userBranchRepo, RolRepo rolRepo, BranchRepo branchRepo, ResourceLoader resourceLoader) {
        this.userRepo = userRepo;
        this.passEncoder = passEncoder;
        this.userBranchRepo = userBranchRepo;
        this.rolRepo = rolRepo;
        this.branchRepo = branchRepo;
        this.resourceLoader = resourceLoader;
    }

	public UserRespDTO registerUser(UserReqDTO userDTO) {
        if (userRepo.findByUserName(userDTO.getUserName()).isPresent()) {
            throw new RuntimeException("El usuario ya existe");
        }
        
        User user = new User();
        user.setName(userDTO.getName());
        user.setUserName(userDTO.getUserName());
        user.setLastName(userDTO.getLastName());
        user.setPassword(passEncoder.encode(userDTO.getPassword()));
        user.setIdRol( userDTO.getIdRol() );
        Timestamp timeNow = Timestamp.from(Instant.now());
        user.setCreatedDate(timeNow);
        user.setUpdatedName(timeNow);

        user = userRepo.save(user);
        
        if(userDTO.getIdRol().equals( Long.valueOf("2") )  ) {
	        String [] lstBranch = userDTO.getSucursales().split(",");
	        UserBranch userBranch = null;
	        for(String id: lstBranch) {
	        	userBranch = new UserBranch();
	        	userBranch.setIdBranch( id );
	        	userBranch.setIdUser(user.getId());
	        	userBranch.setCreatedDate(timeNow);
	        	userBranch.setUpdatedDate(timeNow);
	        	userBranchRepo.save(userBranch);
	        }
		}
        
        UserRespDTO res = new UserRespDTO();
        res.setResult(true);
        res.setUserName(user.getUserName());
        res.setDateResp(timeNow.toString());
        res.setStrResult("OK");

        return res;
    }

	public User getUserByUserName(String userName) {
        return userRepo.findByUserName(userName).orElse(null);
    }
	
	public ValidateRespDTO getDataByUserName(String userName) {
        User u = userRepo.findByUserName(userName).orElse(null);
        ValidateRespDTO r = new ValidateRespDTO();
        r.setName(u.getName() );
        r.setLastName(u.getLastName());
        Rol rol = rolRepo.findById(u.getIdRol()).orElse(null);
        r.setRol(rol.getDescription());
        r.setIdRol(rol.getId());
        
        if(rol.getId().equals( Long.valueOf("2"))) {
	        List<UserBranch> lst = userBranchRepo.findByIdUser(u.getId()).orElse(null);
	        List<BranchDTO> lstBr = new ArrayList<>();
	        for(UserBranch ub: lst) {
	        	BranchDTO br = getOfficeFromJson(ub.getIdBranch());
	        	
//	        	Branch b = branchRepo.findById(ub.getIdBranch()).orElse(null);
//	        	br.setId(b.getId());
//	        	br.setDescription(b.getDescription());
//	        	br.setOffice(b.getOffice());
	        	
	        	lstBr.add(br);
	        }
	        r.setLstBranch(lstBr);
		}
        
        return r;
    }

	public BranchDTO getOfficeFromJson(String id) {
		OfficeResDTO res = null;
		BranchDTO ret = null;
        try {
            Resource resource = resourceLoader.getResource("classpath:offices.json");
            ObjectMapper mapper = new ObjectMapper();
            res = mapper.readValue(resource.getInputStream(), OfficeResDTO.class);
            
            List<OfficeDTO> lstOf = Arrays.asList(res.getTbResultado())
					.stream()
					.filter( ob -> ob.getIdentificador().equals( id ) )
					.collect( Collectors.toList() );					
            
            if(!lstOf.isEmpty()) {
            	ret = new BranchDTO();
            	ret.setDescription( lstOf.get(0).getDescripcion() );
            	ret.setOffice( lstOf.get(0).getIdentificador() );
            }
            return ret;
        } catch (Exception e) {
            System.err.println("Error al obtener el producto desde JSON en login: " + e.getMessage());
            return null;
        }
    }

}
