package com.fincascafe.security;

import com.fincascafe.model.Usuario;
import com.fincascafe.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    @Transactional
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        System.out.println("DEBUG: Intentando cargar usuario: " + email);
        
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> {
                    System.out.println("DEBUG: Usuario no encontrado: " + email);  
                    return new UsernameNotFoundException("Usuario no encontrado con email: " + email);
                });

        System.out.println("DEBUG: Usuario encontrado - ID: " + usuario.getId() + ", Email: " + usuario.getEmail());  
        System.out.println("DEBUG: Password hash en BD: " + usuario.getPassword().substring(0, 20) + "...");  
        System.out.println("DEBUG: TipoUsuario: " + usuario.getTipoUsuario()); 
        System.out.println("DEBUG: Activo: " + usuario.getActivo());  
        
        return usuario; 
    }

    @Transactional
    public UserDetails loadUserById(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado con id: " + id));

        return usuario;
    }
}
