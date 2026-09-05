

package uk.accente.commoImperium;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

//package tells java where this file licves and below spr...applica...tells to start from here and look through the folders
//for the rest of the app
@SpringBootApplication
public class AccenteApplication {

	public static void main(String[] args) {
		SpringApplication.run(AccenteApplication.class, args);//runs the server on including tomcat, so the app listens for requests on the port
	}

}
