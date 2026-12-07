# catdog
Tema: Veterinaria



Clinica veterinaria "Catdog" orientada a la gestion clinica de animales domesticos. El sistema administra el registro de pacientes, controla las atenciones medicas y calcula de manera automatica el costo total de los servicios segun las caracteristicas de cada especie. Facilita la administración diaria de datos entre los tutores y el establecimiento.



ELEMENTO PRINCIPAL, SUS DATOS COMUNES Y SUS TIPOS, CON LOS DATOS PROPIOS DE CADA TIPO Y SU RANGO O LISTA DE OPCIONES



-Elemento Principal: Mascota (Datos comunes: nombre, edad en años (0 a 25), peso en kg (0.5 a 80)).



-Tipo 1 (Perro):

nivel de energia (bajo, medio, alto) y raza(texto).



-Tipo 2 (Gato):

nivel de independencia(independiente, regalon) y tipo de pelo (corto, largo).



VALOR CALCULADO Y REGLA DE CALCULO DE CADA TIPO



-Regla : pero base $20000 mas $5000 si es de energia alta; Gato base $15000 mas $4000 si tiene pelo largo.



COMPORTAMIENTO COMUN Y TIPOS QUE LA COMPARTEN



Vacunable: Metodo aplicarVacuna(), compartido por perro y gato.



ENTIDAD RELACIONADA Y SUS DATOS



Propietario(RUT, nombre completo, telefono de 9 digitos). Un propietario puede tener varias mascotas asociadas.



IDENTIFICADOR UNICO



Codigo de ficha : tres letras y tres numeros( ejemplos : MAS123, PET789).



VALORES DEL ESTADO



Registrado, en atencion, dado de alta.



LIMITE DE ELEMENTOS POR ENTIDAD RELACIONADA Y CAPACIDAD MAXIMA DE CADA TIPO
Limite de 3 mascotas por propietario; capacidad de 5 perros y 5 gatos, en estado activo.


Limite de 3 mascotas por propietario; capacidad de 5 perros y 5 gatos, en estado activo.
