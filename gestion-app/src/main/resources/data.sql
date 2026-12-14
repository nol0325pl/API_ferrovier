-- Gares du scénario
insert into gare(nom, nombre_quais) values ('Le Mans', 1);
insert into gare(nom, nombre_quais) values ('Paris', 3);
insert into gare(nom, nombre_quais) values ('Gare A', 1);
insert into gare(nom, nombre_quais) values ('Gare B', 1);
insert into gare(nom, nombre_quais) values ('Gare C', 1);

-- Trains
insert into train(matricule, type_train, vitesse_max) values ('1234', 'TER', 160);
insert into train(matricule, type_train, vitesse_max) values ('8921', 'TGV', 320);
insert into train(matricule, type_train, vitesse_max) values ('TER-001', 'TER', 160);

-- Wagons du train TER-001 : deux wagons de 20 places, un de 30 places
insert into wagon(numero, places_fenetre, places_couloir, train_id)
select 1, 10, 10, id from train where matricule = 'TER-001';
insert into wagon(numero, places_fenetre, places_couloir, train_id)
select 2, 10, 10, id from train where matricule = 'TER-001';
insert into wagon(numero, places_fenetre, places_couloir, train_id)
select 3, 15, 15, id from train where matricule = 'TER-001';

-- Wagons des trains de démonstration
insert into wagon(numero, places_fenetre, places_couloir, train_id)
select 1, 10, 10, id from train where matricule = '1234';
insert into wagon(numero, places_fenetre, places_couloir, train_id)
select 2, 10, 10, id from train where matricule = '1234';
insert into wagon(numero, places_fenetre, places_couloir, train_id)
select 1, 20, 20, id from train where matricule = '8921';

-- Trajet A -> C passant par B
insert into trajet(train_matricule, duree_minutes, distance_km) values ('TER-001', 50, 42.5);
insert into arret(gare, quai, date_heure, trajet_id)
select 'Gare A', 1, '2026-12-14T08:00:00', id from trajet
where train_matricule = 'TER-001' and distance_km = 42.5;
insert into arret(gare, quai, date_heure, trajet_id)
select 'Gare B', 1, '2026-12-14T08:20:00', id from trajet
where train_matricule = 'TER-001' and distance_km = 42.5;
insert into arret(gare, quai, date_heure, trajet_id)
select 'Gare C', 1, '2026-12-14T08:50:00', id from trajet
where train_matricule = 'TER-001' and distance_km = 42.5;

-- Trajet C -> A passant par B, pour le scénario de réservation par section
insert into trajet(train_matricule, duree_minutes, distance_km) values ('TER-001', 50, 43.0);
insert into arret(gare, quai, date_heure, trajet_id)
select 'Gare C', 1, '2026-12-14T09:00:00', id from trajet
where train_matricule = 'TER-001' and distance_km = 43.0;
insert into arret(gare, quai, date_heure, trajet_id)
select 'Gare B', 1, '2026-12-14T09:20:00', id from trajet
where train_matricule = 'TER-001' and distance_km = 43.0;
insert into arret(gare, quai, date_heure, trajet_id)
select 'Gare A', 1, '2026-12-14T09:50:00', id from trajet
where train_matricule = 'TER-001' and distance_km = 43.0;
