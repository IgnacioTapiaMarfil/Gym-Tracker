package com.example.gymtracker.ui.exercise

/**
 * Animaciones de los ejercicios más comunes, en un formato de texto corto que lee [Moves].
 *
 * Cada bloque empieza con `@id` (y `<base` para heredar de otra), opciones `clave=valor`, el decorado
 * (`scene`) y dos posturas (`start` y `end`; lo que falta en `end` se toma de `start`).
 * Coordenadas: suelo en y=176, y hacia abajo. Ángulos en grados: 0 = derecha, 90 = abajo, -90 = arriba.
 */
internal const val MOVE_DATA = """
@press_banca arms=ik elbow=1 knee=-1 weight=plate trail
scene floor 176 | line 68 133 186 133 8 | line 85 137 85 172 6 | line 171 137 171 172 6 | line 75 173.5 95 173.5 5 | line 161 173.5 181 173.5 5
start hip 163 117 | torso 183 | neck -12 | hand 104 49 | foot 215 170 | foot2 223 171 | toe 0
end hand 124 98

@press_banca_m <press_banca weight=db
start hand 106 50
end hand 120 99

@press_inclinado arms=ik elbow=1 knee=-1 weight=plate trail
scene floor 176 | line 154 126 92 90 8 | line 152 126 194 126 8 | line 172 130 172 172 6 | line 108 100 108 172 6 | line 98 173.5 118 173.5 5 | line 162 173.5 182 173.5 5
start hip 160 112 | torso 210 | neck -10 | hand 110 18 | foot 215 170 | foot2 223 171 | toe 0
end hand 134 79

@press_inclinado_m <press_inclinado weight=db

@cruces_polea view=front arms=fk elbow=-1 knee=-1 cable=238,-38
scene floor 176 | line 245 -52 245 176 6 | line 55 -52 55 176 6
start hip 150 76 | torso -90 | hand 226 -2 | foot 168 170
end hand 150 74

@fondos arms=ik elbow=1 knee=-1
scene floor 176 | line 152 86 152 176 6 | dot 152 82 4.5
start hip 139.6 77 | torso -80 | hand 152 82 | hand2 152 82 | foot 110 139 | toe 120
end hip 137.5 104.4 | torso -70 | foot 107.5 166

@flexiones arms=ik elbow=1 knee=-1
scene floor 176
start hip 103.9 126.3 | torso -20.8 | hand 160 168 | hand2 166 168 | foot 15 160 | foot2 21 160 | toe 115
end hip 109.8 153.9 | torso -3.7

@dominadas view=front arms=ik elbow=1 knee=-1
scene floor 176 | line 92 -64 92 176 5 | line 208 -64 208 176 5 | line 88 -60 212 -60 5
start hip 150 62 | torso -90 | hand 180 -60 | foot 155 156 | toe 80
end hip 150 16 | foot 155 110

@jalon view=front arms=fk elbow=1 knee=-1 thigh=14 weight=fbar cable=150,-90
scene floor 176 | line 125 113 175 113 8 | line 150 117 150 176 6
start hip 150 100 | torso -90 | hand 184 -21 | foot 168 152
end hand 180 30

@remo_barra arms=ik elbow=1 knee=-1 weight=plate trail
scene floor 176
start hip 120 80 | torso -25 | neck 15 | hand 176 117 | foot 140 170
end hand 156 84

@remo_mancuerna arms=ik elbow=1 knee=-1 weight=db
scene floor 176 | line 60 124 190 124 8 | line 75 128 75 172 6 | line 175 128 175 172 6 | line 65 173.5 85 173.5 5 | line 165 173.5 185 173.5 5
start hip 112 72 | torso -5 | neck 10 | hand 173 130 | hand2 176 118 | foot 124 168 | foot2 67 118 | toe2 180
end hand 140 80

@remo_polea arms=ik elbow=1 knee=-1 cable=196,122
scene floor 176 | line 40 154 130 154 8 | line 85 158 85 176 6 | line 199 128 205 168 6
start hip 100 140 | torso -70 | hand 183 104 | foot 188 150 | toe -75
end torso -95 | hand 122 112

@peso_muerto arms=ik elbow=1 knee=-1 weight=plate trail
scene floor 176
start hip 108 118 | torso -30 | neck 10 | hand 155 151 | foot 148 170
end hip 146 76 | torso -90 | neck 0 | hand 147 80

@press_militar arms=ik elbow=1 knee=-1 weight=plate trail
scene floor 176
start hip 150 76 | torso -90 | hand 160 8 | foot 151 170
end hand 150 -48

@press_hombro_m arms=ik elbow=1 knee=-1 weight=db
scene floor 176 | line 112 36 112 124 8 | line 110 124 170 124 8 | line 140 128 140 172 6 | line 130 173.5 150 173.5 5
start hip 128 112 | torso -90 | hand 138 40 | foot 176 170
end hand 130 -12

@laterales view=front arms=fk elbow=-1 knee=-1 weight=db
scene floor 176
start hip 150 76 | torso -90 | hand 172 78 | foot 166 170
end hand 227 20

@face_pull arms=ik elbow=1 knee=-1 cable=250,-2
scene floor 176 | line 258 -60 258 176 6
start hip 150 76 | torso -92 | hand 213 8 | foot 151 170
end hand 172 -4

@encogimientos view=front arms=ik elbow=-1 knee=-1 weight=db
scene floor 176
start hip 150 76 | torso -90 | hand 170 79 | foot 166 170
end shrug 7 | hand 170 72

@curl_barra arms=fk elbow=1 knee=-1 weight=plate
scene floor 176
start hip 150 76 | torso -90 | hand 155 79 | foot 151 170
end hand 158 19

@curl_m <curl_barra weight=db

@curl_martillo <curl_barra weight=hammer

@ext_triceps arms=fk elbow=1 knee=-1 cable=190,-50
scene floor 176 | line 198 -70 198 176 6
start hip 150 76 | torso -88 | hand 175.7 29.1 | foot 151 170
end hand 153 79

@press_frances arms=fk elbow=1 knee=-1 weight=plate
scene floor 176 | line 68 133 186 133 8 | line 85 137 85 172 6 | line 171 137 171 172 6 | line 75 173.5 95 173.5 5 | line 161 173.5 181 173.5 5
start hip 163 117 | torso 183 | neck -12 | hand 102.7 51 | elbow -1 | foot 215 170 | foot2 223 171 | toe 0
end hand 70.5 97 | elbow 1

@sentadilla arms=ik elbow=-1 knee=-1 weight=plate trail
scene floor 176
start hip 148 76 | torso -88 | hand 144 12 | foot 150 170
end hip 112 128 | torso -50 | hand 146 76

@sentadilla_pc <sentadilla weight=none notrail elbow=1
start hand 210 20
end hand 212 80

@prensa arms=ik elbow=1 knee=-1 sled=-45
scene floor 176 | line 91.4 142.3 38.2 105 8 | line 90 144 122 144 8 | line 106 148 106 176 6 | line 163 131 207 87 5 | line 185 109 185 176 6
start hip 100 130 | torso 215 | neck 20 | hand 108 150 | foot 150 110 | toe -135
end foot 178.3 81.7

@ext_cuadriceps arms=ik elbow=1 legs=fk knee=-1 pad=1
scene floor 176 | line 104 40 108 124 8 | line 100 124 160 124 8 | line 130 128 130 172 6 | line 120 173.5 140 173.5 5
start hip 122 112 | torso -95 | hand 128 114 | foot 170 159 | toe 0
end foot 216.6 103.7 | toe -85

@curl_femoral arms=ik elbow=1 legs=fk knee=-1 pad=-1
scene floor 176 | line 70 133 200 133 8 | line 90 137 90 172 6 | line 180 137 180 172 6 | line 80 173.5 100 173.5 5 | line 170 173.5 190 173.5 5
start hip 110 118 | torso 0 | neck -10 | hand 185 140 | foot 15 118 | toe 85
end foot 85.5 77.3 | toe 20

@zancadas arms=ik elbow=1 knee=-1 knee2=-1 weight=db
scene floor 176
start hip 150 88 | torso -90 | hand 153 91 | foot 190 170 | foot2 106 160 | toe 0 | toe2 40
end hip 148 128 | hand 151 131

@zancadas_pc <zancadas weight=none

@rumano arms=ik elbow=1 knee=-1 weight=plate trail
scene floor 176
start hip 146 76 | torso -90 | hand 148 79 | foot 148 170
end hip 126 80 | torso -20 | neck 15 | hand 184 122

@rumano_m <rumano weight=db notrail

@hip_thrust arms=ik elbow=1 knee=-1 weight=plate
scene floor 176 | line 40 137 100 137 8 | line 55 141 55 172 6 | line 90 141 90 172 6
start hip 147.1 156.4 | torso 215 | neck 25 | hand 147 140 | foot 195 170 | toe 0
end hip 157.9 125.1 | torso 177 | neck 20 | hand 158 109

@gemelos arms=ik elbow=1 knee=-1
scene floor 176 | line 169 164 212 164 8 | line 190 168 190 176 6
start hip 157 70 | torso -90 | hand 160 133 | foot 157.1 164.5 | toe -20
end hip 160.4 51 | hand 163.4 114 | foot 160.4 145.8 | toe 40

@bulgara arms=ik elbow=1 knee=-1 knee2=-1 weight=db
scene floor 176 | line 40 138 100 138 8 | line 55 142 55 172 6 | line 90 142 90 172 6
start hip 142 82 | torso -85 | hand 150 85 | foot 178 170 | foot2 92 128 | toe 0 | toe2 190
end hip 136 124 | hand 144 127

@bulgara_pc <bulgara weight=none

@crunch arms=ik elbow=1 knee=-1
scene floor 176
start hip 150 164 | torso 180 | hand 72 158 | foot 200 170 | toe 0
end torso 210 | neck 15 | hand 86 114

@plancha arms=ik elbow=1 knee=-1 static
scene floor 176
start hip 100.7 147.4 | torso -9 | hand 191 171 | hand2 197 171 | foot 8 158 | foot2 14 158 | toe 100

@elev_piernas arms=ik elbow=1 legs=fk knee=-1
scene floor 176
start hip 150 164 | torso 180 | hand 155 166 | foot 244.9 159 | toe -85
end foot 150 69 | toe -175
"""
