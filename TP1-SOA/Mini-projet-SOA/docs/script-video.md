# Script de la vidéo explicative (B4) — environ 5 minutes

| Temps | À l'écran | À dire (idées clés) |
|---|---|---|
| 0:00–0:30 | Titre SangLink + onglets de l'interface | Le problème : un centre de transfusion et des hôpitaux qui doivent partager, en temps réel, le stock de sang et les règles de compatibilité. Utilisateurs : agents du centre, médecins des hôpitaux. |
| 0:30–1:30 | Schéma d'architecture du rapport | 3 parties : service SOAP (règles), service REST (données + MySQL), client Swing. Couches modèle / métier / service dans chaque service. Le métier ne connaît ni HTTP ni SOAP. |
| 1:30–2:15 | `banque-sang.xml`, `.xsd`, exécution de `BanqueSangXml` | Modélisation XML, restrictions XSD (énumération des groupes, pattern CIN, poids ≥ 50, choice, simpleContent). Fichier invalide → 8 erreurs. Requêtes XPath (count, sum, contains, jointure). |
| 2:15–3:15 | `ServeurJWS`, WSDL, SoapUI, Fault | Pourquoi SOAP : règle partagée par des systèmes hospitaliers hétérogènes, contrat WSDL strict, erreurs typées. Montrer @WebService/@WebMethod/@WebParam, le WSDL, le XSD généré, une requête, un SOAP Fault, puis wsimport (proxy) ↔ skeleton côté serveur. JAXB : `DemoJaxb`. |
| 3:15–4:15 | Postman + phpMyAdmin | Pourquoi REST : des ressources (donneurs, poches), verbes HTTP, JSON, codes 201/204/400/404/409. Pourquoi MySQL : clé étrangère poche→donneur, UNIQUE, CHECK. Montrer un POST, l'enregistrement en base, un 409. |
| 4:15–4:50 | Interface Swing, onglet « Demande hôpital » | Démonstration : AB+ / globules rouges / 2 poches → SOAP donne les groupes compatibles, REST les poches disponibles, réservation par PUT. Onglet Stock (niveaux colorés). |
| 4:50–5:00 | Conclusion | Lien avec les applications réparties : WSDL ≈ IDL CORBA, proxy/stub et skeleton comme RMI/CORBA, mais sur HTTP + XML/JSON donc interopérable. |
