Microservice candidature

Module AWD – ESPRIT – 2026-2027 – Atelier 3 : communication synchrone avec Eureka et OpenFeign.

Rôle

candidature permet à un candidat de postuler à une offre d'emploi. Il stocke seulement candidateId et jobId dans sa base MySQL (candidature_db). Il récupère le candidat (service CANDIDAT) et le job (service JOB) avec OpenFeign, en les trouvant par leur nom dans Eureka (aucune URL en dur).

Service	Port	Nom Eureka
Eureka Server	8761	–
candidat	8081	CANDIDAT
job	8082	JOB
candidature	8085	CANDITATURE
Lancer
Démarrer MySQL
Démarrer Eureka
Démarrer candidat et job
Démarrer candidature

Attendre que les 3 services soient UP sur http://localhost:8761.

Configuration (application.properties) : port 8085, MySQL candidature_db (utilisateur root), Eureka sur localhost:8761.

Endpoints (/mic3/candidature)
Méthode	URL	Description
GET	/applications	Liste (filtres candidateId, jobId)
GET	/applications/{id}	Une candidature avec son candidat et son job
POST	/applications	Postuler
PUT	/applications/{id}	Modifier motivation / date
DELETE	/applications/{id}	Supprimer
Règles du POST
Cas	Code
Candidat ou job introuvable	404
Job non disponible	409
Candidat a déjà postulé à ce job	409
Date dans le futur	400
Candidat ou job indisponible (service arrêté)	503
Réponse illisible d'un service	502
Tests (PowerShell)
powershell
# 201 puis 409 (relancer la même commande)
curl.exe -i -X POST http://localhost:8085/mic3/candidature/applications -H "Content-Type: application/json" -d "{\"candidateId\":1,\"jobId\":1,\"motivation\":\"Motive\"}"

# 404 : candidat inexistant
curl.exe -i -X POST http://localhost:8085/mic3/candidature/applications -H "Content-Type: application/json" -d "{\"candidateId\":99,\"jobId\":1,\"motivation\":\"Test\"}"

# 409 : fermer le job puis postuler
curl.exe -i -X PATCH "http://localhost:8082/mic2/jobs/1/availability?available=false"

Les appels Feign sont visibles dans la console : ---> GET http://CANDIDAT/mic1/candidates/1.

