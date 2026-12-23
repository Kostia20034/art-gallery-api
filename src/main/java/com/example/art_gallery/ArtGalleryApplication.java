package com.example.art_gallery;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// The starting point of the backend: the program behind the website that stores
// artworks and messages and answers the site's requests. Running this class
// starts the whole server.
//
// How the folders fit together, in the order a request travels:
//   security    checks who is asking and what they are allowed to do
//   controller  receives the request, like a reception desk
//   service     does the actual work and applies the rules
//   repository  reads from and writes to the database
// Supporting parts:
//   model       what is stored in the database
//   dto         what is sent to and from the website
//   exceptions  turns problems into clear error messages
//   aws         the connection to the online storage for pictures
@SpringBootApplication
public class ArtGalleryApplication {

	public static void main(String[] args) {
		SpringApplication.run(ArtGalleryApplication.class, args);
	}

}
