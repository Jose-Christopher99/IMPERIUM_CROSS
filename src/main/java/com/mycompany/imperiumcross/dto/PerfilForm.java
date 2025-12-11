package com.mycompany.imperiumcross.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.web.multipart.MultipartFile;

public class PerfilForm {

    // Campos de Persona
    @NotBlank(message = "Tipo de documento es requerido")
    private String tipoDoc;

    @NotBlank(message = "Documento es requerido")
    @Pattern(regexp = "\\d+", message = "Documento solo debe contener números")
    private String documento;

    @NotBlank(message = "Nombre es requerido")
    @Pattern(regexp = "^[A-Za-zÁÉÍÓÚÑáéíóúñ\\s]+$", message = "Nombre solo puede contener letras")
    private String nombre;

    @NotBlank(message = "Apellido paterno es requerido")
    @Pattern(regexp = "^[A-Za-zÁÉÍÓÚÑáéíóúñ\\s]+$", message = "Apellido paterno solo puede contener letras")
    private String apellidoP;

    @NotBlank(message = "Apellido materno es requerido")
    @Pattern(regexp = "^[A-Za-zÁÉÍÓÚÑáéíóúñ\\s]+$", message = "Apellido materno solo puede contener letras")
    private String apellidoM;

    @Pattern(regexp = "\\d{7,9}", message = "Teléfono debe ser numérico (7-9 dígitos)")
    private String telefono;

    // Campos de Usuario
    @NotBlank(message = "Correo es requerido")
    @Email(message = "Correo debe ser un email válido")
    private String correo;

    // Cambio de contraseña
    private String nuevaContrasena;
    private String confirmarContrasena;

    // Imagen de perfil
    private MultipartFile fotoPerfil;

    // Getters y Setters
    public String getTipoDoc() {
        return tipoDoc;
    }

    public void setTipoDoc(String tipoDoc) {
        this.tipoDoc = tipoDoc;
    }

    public String getDocumento() {
        return documento;
    }

    public void setDocumento(String documento) {
        this.documento = documento;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellidoP() {
        return apellidoP;
    }

    public void setApellidoP(String apellidoP) {
        this.apellidoP = apellidoP;
    }

    public String getApellidoM() {
        return apellidoM;
    }

    public void setApellidoM(String apellidoM) {
        this.apellidoM = apellidoM;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getNuevaContrasena() {
        return nuevaContrasena;
    }

    public void setNuevaContrasena(String nuevaContrasena) {
        this.nuevaContrasena = nuevaContrasena;
    }

    public String getConfirmarContrasena() {
        return confirmarContrasena;
    }

    public void setConfirmarContrasena(String confirmarContrasena) {
        this.confirmarContrasena = confirmarContrasena;
    }

    public MultipartFile getFotoPerfil() {
        return fotoPerfil;
    }

    public void setFotoPerfil(MultipartFile fotoPerfil) {
        this.fotoPerfil = fotoPerfil;
    }
}
