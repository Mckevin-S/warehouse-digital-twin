-- Trois scénarios pour découvrir l'application : une journée normale, un pic d'activité, et la réponse au pic.
insert into scenario (id, name, description, parameters, created_at) values
('6f1d2b8e-0001-4c3a-9a51-2d7e1c000001', 'Journée de référence',
 'Une journée ordinaire : 3 quais, 4 préparateurs, un camion toutes les 40 minutes et une commande toutes les 12 minutes.',
 '{"durationHours":24,"docks":3,"storageCapacity":600,"initialStock":200,"pickers":4,"truckInterarrivalMinutes":40.0,"palletsPerTruckMin":10,"palletsPerTruckMax":26,"unloadMinutesPerPallet":2.5,"orderInterarrivalMinutes":12.0,"palletsPerOrderMin":1,"palletsPerOrderMax":6,"pickMinutesPerPallet":6.0,"seed":2027}',
 '2026-11-27T08:00:00Z'),
('6f1d2b8e-0002-4c3a-9a51-2d7e1c000002', 'Pic de fin d''année',
 'Même entrepôt, activité doublée : un camion toutes les 20 minutes et une commande toutes les 6 minutes.',
 '{"durationHours":24,"docks":3,"storageCapacity":600,"initialStock":200,"pickers":4,"truckInterarrivalMinutes":20.0,"palletsPerTruckMin":10,"palletsPerTruckMax":26,"unloadMinutesPerPallet":2.5,"orderInterarrivalMinutes":6.0,"palletsPerOrderMin":1,"palletsPerOrderMax":6,"pickMinutesPerPallet":6.0,"seed":2027}',
 '2026-11-27T08:05:00Z'),
('6f1d2b8e-0003-4c3a-9a51-2d7e1c000003', 'Pic avec renforts',
 'Le pic de fin d''année avec un quai et trois préparateurs de plus.',
 '{"durationHours":24,"docks":4,"storageCapacity":600,"initialStock":200,"pickers":7,"truckInterarrivalMinutes":20.0,"palletsPerTruckMin":10,"palletsPerTruckMax":26,"unloadMinutesPerPallet":2.5,"orderInterarrivalMinutes":6.0,"palletsPerOrderMin":1,"palletsPerOrderMax":6,"pickMinutesPerPallet":6.0,"seed":2027}',
 '2026-11-27T08:10:00Z');
