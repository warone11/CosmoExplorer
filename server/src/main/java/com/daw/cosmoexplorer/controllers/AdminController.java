package com.daw.cosmoexplorer.controllers;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.daw.cosmoexplorer.AdminStatisticsService;
import com.daw.cosmoexplorer.dto.StatisticsDTO;
import com.daw.cosmoexplorer.model.Role;
import com.daw.cosmoexplorer.model.User;
import com.daw.cosmoexplorer.repositories.RoleRepository;
import com.daw.cosmoexplorer.repositories.UserRepository;



@RestController
@RequestMapping("/api/admin")
public class AdminController {
    final UserRepository userRepository;
    final RoleRepository roleRepository;
    private final AdminStatisticsService statisticsService;
    public AdminController(UserRepository userRepository, RoleRepository roleRepository,AdminStatisticsService statisticsService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.statisticsService = statisticsService;
    }
    @GetMapping("/users")
    public List<User> getAllUsers(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue="20") int size) {
        var users = userRepository.findAll(Pageable.ofSize(size).withPage(page)).getContent();
        //remove passwords
        users.forEach(u->{u.password=null;});
        return users;
    }
    @GetMapping("/users/{id}")
    public User getUser(@PathVariable Long id) {
        return userRepository.findById(id).orElse(null);
    }
    @PutMapping("users/{id}/role")
    public ResponseEntity<?> changeRole(@PathVariable Long id, @RequestBody Long roleId) {
        User entity = userRepository.findById(id).orElse(null);
        Role role = roleRepository.findById(roleId).orElse(null);
        if (entity == null || role==null) {
            return new ResponseEntity<>(HttpStatusCode.valueOf(404));
        }
        //last admin FailSafe
        if(role.name.equals(Role.ROLE_USER)&&entity.role.name.equals(Role.ROLE_ADMIN)&&userRepository.countByRole(role)==1) return new ResponseEntity<>("No se puede cambiar el rol del último administrador",HttpStatusCode.valueOf(400)); 
        entity.role=role;
        userRepository.save(entity);
        
        return new ResponseEntity<>(HttpStatusCode.valueOf(200));
    }
    @PatchMapping("users/{id}/status")
    public ResponseEntity<?> modifyUser(@PathVariable Long id, @RequestBody boolean status){
        User entity = userRepository.findById(id).orElse(null);
        if (entity == null) {
            return new ResponseEntity<>(HttpStatusCode.valueOf(404));
        }
        entity.enabled=status;
        userRepository.save(entity);
        return new ResponseEntity<>(HttpStatusCode.valueOf(200));
    }
    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        User entity = userRepository.findById(id).orElse(null);
        if (entity == null) {
            return new ResponseEntity<>(HttpStatusCode.valueOf(404));
        }
        userRepository.delete(entity);
        return new ResponseEntity<>(HttpStatusCode.valueOf(200));
    }
    @GetMapping("/statistics")
    public ResponseEntity<StatisticsDTO> getStatistics() {
        return ResponseEntity.ok(statisticsService.getStatistics());
    }
    
    
}
