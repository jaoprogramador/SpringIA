Requisitos
############
Java 21 con Spring Boot
Docker Desktop -  Contenedor Posgress
iniciamos en contenedor de BD:
    -docker start posgress-recetas

API para gestionar las recetas grastronomicas organizadas por categorias
Endpoints:
    http://localhost:8090/api/recetas/5
    http://localhost:8090/api/recetas/search/rroz
    
    http://localhost:8090/api/categorias/5
    http://localhost:8090/api/categorias/search/lian
GET http://localhost:8090/api/categorias/page?pageNumber=0&pageSize=5&sortField=nombre&sortDir=desc
    http://localhost:8090/api/categorias/page
    http://localhost:8090/api/recetas/page
    http://localhost:8090/api/recetas/page?pageNumber=0&pageSize=5&sortField=titulo&sortDir=desc

26.- Añadir ordenamiento a nuestra consultas - CategoriaRepository - CategoriaServiceImpl
Sin usar ORDER BY c.nombre ASC en el HQL y sí pasando desde el serviceImpl el parametro Sort

27.- Optimizar nuestros endpoint con Paginación: crear un nuevo metodo en el repository que encapsula en un Page el listado de recetas, 
implementamos el método, creamos un dtoRecetaPage y en el controller creamos un endpoint que llama a este servicio

40-41.- Creamos un api con open api: creamos contrato e implementamos entity, repository, service, controller y config a bd
- creamos un contrato con salidad, endpoints, entidades, propiedades, tipo...errores
- ajustamos el pom con los plugin de apiFirst
- justamos los endpoint de swagger en application.properties
- creamos entidad
- en el pom implementamos el api qu se nos ha generado con el clean-install
- creamos en entity, repository, service...
- en el controller llamamos al service
- probamos los endpoints desde postman

- 43.- Añadir validaciones en el Bodyrequest con validation y en la URL
- añadimos la dependencia validation al pom
- añadimos en el contrato las validaciones required, maxlength, minlengt, required...openApi/api-restaurante.yml
- creamos un fichero validationMessagers src/main/resources/ValidationMessages.properties
- creamos un bean  para cargar el fichero de mensajes src/main/java/com/jao/recetas/config/ValidationConfig.java
- añadimos la captura de mensajes en el ExceptionHandler src/main/java/com/jao/recetas/util/exception/GlobalExceptionHandler.java
- http://localhost:8090/swagger-ui/index.html
- EndPoints:
- GET http://localhost:8090/restaurantes/
- POST http://localhost:8090/restaurantes/
- GET http://localhost:8090/restaurantes/buscar?ciudad=Madrid&estrellas=3
- Abrimos postman para testear si ponemos los parametros en url los resultados de las validaciones
- GET http://localhost:8090/restaurantes/buscar?ciudad=Madrid&estrellas=3