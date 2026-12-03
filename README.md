Requisitos
############
Java 21 con Spring Boot
Docker Desktop -  Contenedor Posgress
iniciamos en contenedor de BD:
    -docker start posgress-recetas

56.- Desarrollar un chat usando IA en la nube con el proveedor mistral
https://mistral.ai/
-accedemos a mistral con oauth
-checkeamos que es una cuentra gratuita
-vamos a API keys y nos pedirá el tlf para validar que no creamos muchas cuentas
-mstrl_wLWO7VVcAAh6DHB2CAGlYu4Uvwd1fhu3_0xQS70
creamos una variable de entorno con esa clave MISTRAL_APIKEY
-ponemos dependencias de mistral ai , spring web, lombok
- revisamos la documentación oficial de mistral
- https://docs.spring.io/spring-ai/reference/api/chat/mistralai-chat.html#page-title
- definimos la configuracion en application.properties
- creamos un controller creando el endpoint
- probamos en postman GET localhost:8090:/api/question?query=
- ahora creamos un bean config con la configuracion y quitamos del application.properties menos el apikey que es obligatoria