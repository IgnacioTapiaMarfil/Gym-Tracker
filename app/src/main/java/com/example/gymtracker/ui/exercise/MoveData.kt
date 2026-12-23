package com.example.gymtracker.ui.exercise

/**
 * Animaciones de los ejercicios de la lista, en un formato de texto corto que lee [Moves].
 *
 * Cada bloque empieza con `@id` (y `<base` para heredar de otra), opciones `clave=valor`, el decorado
 * (`scene`) y dos posturas (`start` y `end`; lo que falta en `end` se toma de `start`).
 * Coordenadas: suelo en y=176, y hacia abajo. Ángulos en grados: 0 = derecha, 90 = abajo, -90 = arriba.
 */
internal const val MOVE_DATA = """
@press_banca arms=ik elbow=1 knee=-1 weight=plate trail
scene floor 176 | pad 68 133 186 133 8 | line 85 137 85 172 6 | line 171 137 171 172 6 | line 75 173.5 95 173.5 5 | line 161 173.5 181 173.5 5
start hip 163 117 | torso 183 | neck -12 | hand 104 49 | foot 215 170 | toe 0
end hand 124 98
@press_banca_m <press_banca weight=db
start hand 106 50
end hand 120 99
@press_inclinado arms=ik elbow=1 knee=-1 weight=plate trail
scene floor 176 | pad 154 126 92 90 8 | pad 152 126 194 126 8 | line 172 130 172 172 6 | line 108 100 108 172 6 | line 98 173.5 118 173.5 5 | line 162 173.5 182 173.5 5
start hip 160 112 | torso 210 | neck -10 | hand 110 18 | foot 215 170 | toe 0
end hand 134 79
@press_inclinado_m <press_inclinado weight=db
@cruces_polea view=front arms=fk elbow=-1 knee=-1 weight=handle cable=238,-38
scene floor 176 | tower 238 -52 176 1
start hip 150 76 | torso -90 | hand 226 -2 | foot 168 170
end hand 150 74
@fondos arms=ik elbow=-1 knee=-1
scene floor 176 | line 152 86 152 176 6 | dot 152 82 4.5
start hip 139.6 77 | torso -80 | hand 152 82 | hand2 152 82 | foot 110 139 | toe 120
end hip 137.5 104.4 | torso -70 | foot 107.5 166
@flexiones arms=ik elbow=1 knee=-1
scene floor 176
start hip 103.9 126.3 | torso -20.8 | hand 160 168 | hand2 166 168 | foot 15 160 | toe 115
end hip 109.8 153.9 | torso -3.7
@dominadas view=front arms=ik elbow=1 knee=-1
scene floor 176 | line 92 -64 92 176 5 | line 208 -64 208 176 5 | line 88 -60 212 -60 5
start hip 150 62 | torso -90 | hand 180 -60 | foot 155 156 | toe 80
end hip 150 16 | foot 155 110
@jalon view=front arms=fk elbow=1 knee=-1 thigh=14 weight=fbar cable=150,-90
scene floor 176 | tower 150 -100 176 1 | pad 125 113 175 113 8 | line 150 117 150 176 6 | pad 132 92 168 92 10
start hip 150 100 | torso -90 | hand 184 -21 | foot 168 152
end hand 180 30
@remo_barra arms=ik elbow=1 knee=-1 weight=plate trail
scene floor 176
start hip 120 80 | torso -25 | neck 15 | hand 176 117 | foot 140 170
end hand 156 84
@remo_mancuerna arms=ik elbow=1 knee=-1 weight=db
scene floor 176 | pad 60 124 190 124 8 | line 75 128 75 172 6 | line 175 128 175 172 6 | line 65 173.5 85 173.5 5 | line 165 173.5 185 173.5 5
start hip 112 72 | torso -5 | neck 10 | hand 173 130 | hand2 176 118 | foot 124 168 | foot2 67 118 | toe2 180
end hand 140 80
@remo_polea arms=ik elbow=1 knee=-1 weight=handle cable=208,122
scene floor 176 | tower 208 -20 176 1 | pad 40 154 130 154 8 | line 85 158 85 176 6 | line 60 173.5 110 173.5 5 | line 196 128 200 170 6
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
scene floor 176 | pad 112 36 112 124 8 | pad 110 124 170 124 8 | line 140 128 140 172 6 | line 130 173.5 150 173.5 5
start hip 128 112 | torso -90 | hand 138 40 | foot 176 170
end hand 130 -12
@laterales view=front arms=fk elbow=-1 knee=-1 weight=db
scene floor 176
start hip 150 76 | torso -90 | hand 172 78 | foot 166 170
end hand 227 20
@face_pull arms=ik elbow=1 knee=-1 weight=rope cable=250,-2
scene floor 176 | tower 250 -60 176 1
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
@ext_triceps arms=fk elbow=1 knee=-1 weight=handle cable=196,-50
scene floor 176 | tower 196 -70 176 1
start hip 150 76 | torso -88 | hand 175.7 29.1 | foot 151 170
end hand 153 79
@press_frances arms=fk elbow=1 knee=-1 weight=plate
scene floor 176 | pad 68 133 186 133 8 | line 85 137 85 172 6 | line 171 137 171 172 6 | line 75 173.5 95 173.5 5 | line 161 173.5 181 173.5 5
start hip 163 117 | torso 183 | neck -12 | hand 102.7 51 | elbow -1 | foot 215 170 | toe 0
end hand 70.5 97 | elbow 1
@sentadilla arms=ik elbow=-1 knee=-1 weight=plate trail
scene floor 176
start hip 148 76 | torso -88 | hand 144 12 | foot 150 170
end hip 112 128 | torso -50 | hand 146 76
@sentadilla_pc <sentadilla weight=none notrail elbow=1
start hand 210 20
end hand 212 80
@prensa arms=ik elbow=1 knee=-1 sled=-45 sledplates
scene floor 176 | pad 91.4 142.3 38.2 105 8 | pad 90 144 122 144 8 | line 106 148 106 176 6 | line 163 131 207 87 5 | line 185 109 185 176 6
start hip 100 130 | torso 215 | neck 20 | hand 108 150 | foot 150 110 | toe -135
end foot 178.3 81.7
@ext_cuadriceps arms=ik elbow=1 legs=fk knee=-1 pad=1
scene floor 176 | stack 58 176 7 20 | pad 104 40 108 124 8 | pad 100 124 160 124 8 | line 130 128 130 172 6 | line 120 173.5 140 173.5 5 | lever 170 118 0 0 1
start hip 122 112 | torso -95 | hand 128 114 | foot 170 159 | toe 0
end foot 216.6 103.7 | toe -85
@curl_femoral arms=ik elbow=1 legs=fk knee=-1 pad=-1
scene floor 176 | stack -40 176 7 40 | pad 70 133 200 133 8 | line 90 137 90 172 6 | line 180 137 180 172 6 | line 80 173.5 100 173.5 5 | line 170 173.5 190 173.5 5 | lever 62 120 0 0 1
start hip 110 118 | torso 0 | neck -10 | hand 185 140 | foot 15 118 | toe 85
end foot 85.5 77.3 | toe 200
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
scene floor 176 | pad 40 137 100 137 8 | line 55 141 55 172 6 | line 90 141 90 172 6
start hip 147.1 156.4 | torso 215 | neck 25 | hand 147 140 | foot 195 170 | toe 0
end hip 157.9 125.1 | torso 177 | neck 20 | hand 158 109
@gemelos arms=ik elbow=1 knee=-1
scene floor 176 | pad 169 164 212 164 8 | line 190 168 190 176 6
start hip 157 70 | torso -90 | hand 160 133 | foot 157.1 164.5 | toe -20
end hip 160.4 51 | hand 163.4 114 | foot 160.4 145.8 | toe 40
@bulgara arms=ik elbow=1 knee=-1 knee2=-1 weight=db
scene floor 176 | pad 40 138 100 138 8 | line 55 142 55 172 6 | line 90 142 90 172 6
start hip 142 82 | torso -85 | hand 150 85 | foot 178 170 | foot2 92 128 | toe 0 | toe2 190
end hip 136 124 | hand 144 127
@bulgara_pc <bulgara weight=none
@crunch arms=ik elbow=1 knee=-1
scene floor 176
start hip 150 164 | torso 180 | hand 72 158 | foot 200 170 | toe 0
end torso 210 | neck 15 | hand 86 114
@plancha arms=ik elbow=1 knee=-1 static
scene floor 176
start hip 100.7 147.4 | torso -9 | hand 191 171 | hand2 197 171 | foot 8 158 | toe 100
@elev_piernas arms=ik elbow=1 legs=fk knee=-1
scene floor 176
start hip 150 164 | torso 180 | hand 155 166 | foot 244.9 159 | toe -85
end foot 150 69 | toe -175
@peso_muerto_m <peso_muerto weight=db notrail
@rack_pull <peso_muerto
start hip 124 82 | torso -38 | neck 10 | hand 160 126
@encogimientos_b <encogimientos weight=fbar
@press_militar_sentado <press_hombro_m weight=plate trail
@press_hombro_maq <press_hombro_m weight=handle
scene floor 176 | pad 112 36 112 124 8 | pad 110 124 170 124 8 | line 140 128 140 172 6 | line 130 173.5 150 173.5 5 | line 82 70 82 176 7 | line 66 176 98 176 5 | lever 82 70 22 13
@press_arnold <press_hombro_m
start hand 150 20 | elbow 1
@press_banca_maq <press_banca notrail
scene floor 176 | smith 114 -10 176 | pad 68 133 186 133 8 | line 85 137 85 172 6 | line 171 137 171 172 6 | line 75 173.5 95 173.5 5 | line 161 173.5 181 173.5 5
start hand 114 49
end hand 114 98
@press_inclinado_maq <press_inclinado notrail
scene floor 176 | smith 124 -40 176 | pad 154 126 92 90 8 | pad 152 126 194 126 8 | line 172 130 172 172 6 | line 108 100 108 172 6 | line 98 173.5 118 173.5 5 | line 162 173.5 182 173.5 5
start hand 124 20
end hand 124 80
@press_frances_m <press_frances weight=db
@curl_polea <curl_barra weight=handle cable=196,172
scene floor 176 | tower 196 0 176 1
@laterales_polea <laterales weight=none cable=120,172
@laterales_maq view=front arms=fk elbow=-1 knee=-1 weight=handle
scene floor 176 | stack 206 176 7 -10 | line 150 88 150 176 6 | pad 122 88 178 88 10 | line 128 173.5 172 173.5 5 | pad 150 -10 150 76 26 | lever 168 14 0 0
start hip 150 80 | torso -90 | hand 170 82 | foot 164 170
end hand 227 24
@elev_frontales arms=fk elbow=1 knee=-1 weight=db
scene floor 176
start hip 150 76 | torso -90 | hand 155 79 | foot 151 170
end hand 212 16
@elev_frontales_b <elev_frontales weight=plate
@elev_frontales_polea <elev_frontales weight=none cable=118,172
@remo_menton view=front arms=ik elbow=-1 knee=-1 weight=fbar
scene floor 176
start hip 150 76 | torso -90 | hand 160 80 | foot 166 170
end hand 162 30
@remo_menton_m <remo_menton weight=db
@remo_menton_polea <remo_menton cable=150,176
@pullover arms=fk elbow=1 knee=-1 weight=db
scene floor 176 | pad 68 133 186 133 8 | line 85 137 85 172 6 | line 171 137 171 172 6 | line 75 173.5 95 173.5 5 | line 161 173.5 181 173.5 5
start hip 163 117 | torso 183 | neck -12 | hand 106 57 | foot 215 170 | toe 0
end hand 48 124
@press_declinado arms=ik elbow=1 knee=-1 weight=plate trail
scene floor 176 | pad 89 147 191 120 8 | line 110 142 110 172 6 | line 175 124 175 172 6 | line 100 173.5 120 173.5 5 | line 165 173.5 185 173.5 5 | line 205 122 205 172 6 | dot 212 134 6
start hip 163 112 | torso 165 | neck -12 | hand 108 60 | foot 214 156 | toe -20
end hand 126 106
@press_declinado_m <press_declinado weight=db notrail
@remo_apoyo arms=ik elbow=1 knee=-1 weight=db
scene floor 176 | pad 124 88 151 65 10 | line 138 80 138 172 6 | line 116 173.5 166 173.5 5
start hip 100 82 | torso -40 | neck 15 | hand 150 107 | foot 86 170
end hand 134 70
@hiperextensiones arms=ik elbow=1 knee=-1
scene floor 176 | line 66 172 150 108 6 | line 122 130 122 176 6 | line 108 173.5 136 173.5 5 | dot 152 94 7 | dot 78 140 6 | line 72 150 98 174 6
start hip 150 80 | torso 70 | neck 0 | hand 158 120 | foot 84 148 | toe 45
end torso -45 | neck 5 | hand 182 56
@buenos_dias arms=ik elbow=-1 knee=-1 weight=plate trail
scene floor 176
start hip 146 76 | torso -90 | hand 144 12 | foot 148 170
end hip 128 80 | torso -15 | neck 15 | hand 182 58
@curl_predicador arms=fk elbow=1 knee=-1 weight=plate
scene floor 176 | pad 140 76 180 112 8 | line 166 104 166 172 6 | pad 95 124 140 124 8 | line 118 128 118 172 6 | line 108 173.5 176 173.5 5
start hip 120 120 | torso -80 | hand 177.6 104.1 | foot 152 170
end hand 150 52
@curl_predicador_m <curl_predicador weight=db
@curl_predicador_maq <curl_predicador weight=handle
scene floor 176 | stack 196 176 7 0 | pad 140 76 180 112 8 | line 166 104 166 172 6 | pad 95 124 140 124 8 | line 118 128 118 172 6 | line 108 173.5 176 173.5 5 | lever 160 98 0 0
@curl_concentrado arms=fk elbow=1 knee=-1 weight=db
scene floor 176 | pad 70 134 140 134 8 | line 82 138 82 172 6 | line 128 138 128 172 6
start hip 120 128 | torso -60 | neck 20 | hand 164 140 | foot 172 172
end hand 152 92
@ext_triceps_cabeza arms=fk elbow=-1 knee=-1 weight=db
scene floor 176
start hip 150 76 | torso -90 | hand 128 6 | foot 151 170
end hand 147 -48
@ext_triceps_cabeza_polea <ext_triceps_cabeza weight=rope cable=90,172
scene floor 176 | tower 90 -60 176 -1
@patada_triceps arms=fk elbow=-1 knee=-1 weight=db
scene floor 176 | pad 60 124 190 124 8 | line 75 128 75 172 6 | line 175 128 175 172 6 | line 65 173.5 85 173.5 5 | line 165 173.5 185 173.5 5
start hip 112 72 | torso -5 | neck 10 | hand 136 101 | hand2 176 118 | foot 124 168 | foot2 67 118 | toe2 180
end hand 108 72
@patada_triceps_polea <patada_triceps weight=handle cable=216,150
scene floor 176 | tower 216 40 176 1 | pad 60 124 190 124 8 | line 75 128 75 172 6 | line 175 128 175 172 6 | line 65 173.5 85 173.5 5 | line 165 173.5 185 173.5 5
@fondos_bancos arms=ik elbow=-1 knee=-1
scene floor 176 | pad 55 128 120 128 8 | line 64 132 64 176 6 | line 112 132 112 176 6
start hip 126 122 | torso -95 | hand 118 124 | hand2 118 124 | foot 215 168 | toe -70
end hip 128 150
@sentadilla_frontal <sentadilla elbow=1
start hand 172 18
end torso -68 | hand 158 66
@sentadilla_goblet <sentadilla weight=db notrail elbow=1
start hand 164 40
end torso -62 | hand 164 92
@sentadilla_hack arms=ik elbow=1 knee=-1 yoke=112
scene floor 176 | line 104 -2 150 172 6 | line 150 175 196 160 6 | pad 116 60 150 170 7
start hip 140 78 | torso -105 | hand 134 22 | foot 166 168 | toe -20
end hip 153 126 | hand 146 70
@curl_femoral_sentado arms=ik elbow=1 legs=fk knee=-1 pad=-1
scene floor 176 | stack 58 176 7 20 | pad 104 40 108 124 8 | pad 100 124 160 124 8 | line 130 128 130 172 6 | line 120 173.5 140 173.5 5 | pad 150 100 186 100 8 | lever 170 112 0 0 1
start hip 122 112 | torso -95 | hand 128 114 | foot 216.6 103.7 | toe -85
end foot 158 156 | toe 15
@puente_gluteo arms=ik elbow=-1 knee=-1
scene floor 176
start hip 150 163 | torso 180 | neck 10 | hand 152 171 | foot 190 170 | toe 0
end hip 150 128 | torso 151 | neck 25
@patada_gluteo arms=ik elbow=1 knee=-1 legs=fk
scene floor 176 | stack 214 176 7 0 | pad 186 60 186 100 10 | line 186 80 214 80 5 | lever 150 100 0 0 1
start hip 150 76 | torso -82 | hand 205 44 | foot 152 170 | foot2 150 170
end foot 92 140 | toe 40
@subidas_banco arms=ik elbow=1 knee=-1 knee2=-1 weight=db
scene floor 176 | pad 130 140 200 140 8 | line 134 144 134 176 6 | line 196 144 196 176 6
start hip 140 84 | torso -85 | hand 148 88 | foot 166 134 | foot2 122 170 | toe 0 | toe2 0
end hip 160 42 | torso -90 | hand 162 46 | foot2 150 120 | toe2 40
@gemelos_sentado arms=ik elbow=1 knee=-1
scene floor 176 | pad 95 124 140 124 8 | line 118 128 118 172 6 | line 176 172 204 172 6 | line 172 104 222 96 6 | line 222 96 222 176 6 | line 206 176 238 176 5 | pad 172 104 172 104 14
start hip 120 120 | torso -88 | hand 160 118 | foot 169.6 168 | toe -15
end foot 173.4 156 | toe 40
@crunch_polea arms=fk elbow=1 knee=-1 weight=rope cable=198,-40
scene floor 176 | tower 198 -60 176 1
start hip 138 118 | torso -78 | hand 164 46 | foot 92 170 | toe 180
end hip 128 124 | torso -18 | neck 25 | hand 186 118
@crunch_maq arms=fk elbow=1 knee=-1 weight=handle
scene floor 176 | stack 58 176 7 10 | pad 104 40 108 124 8 | pad 100 124 160 124 8 | line 130 128 130 172 6 | line 120 173.5 140 173.5 5 | pad 178 156 178 156 13 | lever 112 28 0 0
start hip 122 112 | torso -95 | hand 128 36 | foot 170 162 | toe 0
end torso -40 | neck 15 | hand 178 82
@elev_piernas_colgado arms=ik elbow=1 legs=fk knee=-1
scene floor 176 | line 110 -60 190 -60 5
start hip 150 64 | torso -90 | hand 152 -60 | foot 150 159 | toe 80
end foot 244 62 | toe -10
@rueda_abdominal arms=ik elbow=1 knee=-1 weight=plate
scene floor 170
start hip 105 118 | torso -20 | neck 15 | hand 165 147 | foot 60 166 | toe 180
end hip 150 138 | torso -5 | neck 10 | hand 262 147
@sit_up arms=fk elbow=1 knee=-1
scene floor 176
start hip 150 164 | torso 180 | hand 72 158 | foot 200 170 | toe 0
end torso 245 | neck 10 | hand 112 96
@remo_invertido arms=ik elbow=1 knee=-1
scene floor 176 | line 135 -10 135 176 4 | line 135 70 150 70 4 | dot 150 70 5
start hip 208 150 | torso 195 | neck 0 | hand 150 70 | hand2 150 70 | foot 296 170 | toe -70
end hip 205 127 | torso 207
@curl_nordico arms=fk elbow=1 knee=-1
scene floor 176 | dot 84 160 6 | line 70 170 150 170 6
start hip 132 117 | torso -88 | hand 150 70 | foot 84 166 | toe 180
end hip 173.5 144.7 | torso -25 | neck 10 | hand 262 152
@swing arms=fk elbow=1 knee=-1 weight=kb
scene floor 176
start hip 125 82 | torso -30 | neck 15 | hand 150 112 | foot 150 170
end hip 148 76 | torso -90 | neck 0 | hand 212 16
@escaladores arms=ik elbow=1 knee=1 legs=fk
scene floor 176
start hip 103.9 126.3 | torso -20.8 | hand 160 168 | hand2 166 168 | foot 15 160 | foot2 15 160 | toe 115 | toe2 115
end foot 122 150 | toe 80
@bulgara_b <bulgara weight=plate elbow=-1
start hand 144 18
end hand 137 60
@zancadas_b <zancadas weight=plate elbow=-1
start hand 146 24
end hand 144 64
@gemelos_b <gemelos weight=plate elbow=-1
start hand 153 6
end hand 156.4 -13
@fondos_maq arms=ik elbow=-1 knee=-1 weight=handle
scene floor 176 | stack 64 176 7 30 | pad 112 36 112 124 8 | pad 110 124 170 124 8 | line 140 128 140 172 6 | line 130 173.5 150 173.5 5 | lever 92 78 0 0
start hip 128 112 | torso -90 | hand 136 86 | foot 176 170
end hand 131 114
@dominadas_asistidas arms=ik elbow=1 knee=-1 sled=90 lift=-20
scene floor 176 | line 110 -60 200 -60 5 | line 196 -60 196 176 5 | stack 206 176 7 -50
start hip 150 70 | torso -90 | hand 156 -58 | foot 112 118 | toe 180
end hip 150 32 | foot 112 80
@dominadas_cerradas <dominadas
start hand 166 -60
@jalon_estrecho arms=ik elbow=1 knee=-1 weight=handle cable=176,-92
scene floor 176 | tower 216 -100 176 1 | wire 216 -92 176 -92 | pad 120 116 172 116 8 | line 146 120 146 176 6 | line 130 173.5 162 173.5 5 | pad 182 92 182 92 14
start hip 145 104 | torso -100 | neck 5 | hand 172 -22 | foot 196 170
end hand 160 50
@jalon_supino <jalon
start hand 168 -22
end hand 167 34
@remo_pendlay arms=ik elbow=1 knee=-1 weight=plate trail
scene floor 176
start hip 112 96 | torso -10 | neck 15 | hand 172 150 | foot 140 170
end hand 160 104
@sentadilla_multi <sentadilla notrail
scene floor 176 | smith 146 -50 176
start hip 150 76 | foot 160 170 | hand 146 12
end hip 116 128 | hand 146 76
@elev_frontales_disco <elev_frontales_b
@press_pecho_maq arms=ik elbow=1 knee=-1 weight=handle
scene floor 176 | stack 64 176 7 10 | pad 112 36 112 124 8 | pad 110 124 170 124 8 | line 140 128 140 172 6 | line 130 173.5 150 173.5 5 | lever 116 8 0 0
start hip 128 112 | torso -90 | hand 152 66 | foot 176 170
end hand 189 62
@aperturas view=front arms=fk elbow=-1 knee=-1 weight=db
scene pad 150 -34 150 132 46 | pad 150 -34 150 -20 46
start hip 150 76 | torso -90 | hand 228 20 | foot 190 160 | toe 90
end hand 156 26
@aperturas_maq view=front arms=fk elbow=-1 knee=-1 weight=handle
scene floor 176 | stack 238 176 7 -30 | pad 150 -20 150 88 30 | pad 122 88 178 88 10 | line 150 88 150 176 6 | line 128 173.5 172 173.5 5 | lever 176 -24 0 0
start hip 150 80 | torso -90 | hand 228 24 | foot 164 170
end hand 157 26
@cruces_bajos view=front arms=fk elbow=-1 knee=-1 weight=handle cable=238,166
scene floor 176 | tower 238 -52 176 1
start hip 150 76 | torso -90 | hand 210 92 | foot 168 170
end hand 156 8
@pullover_polea arms=fk elbow=1 knee=-1 weight=handle cable=232,-40
scene floor 176 | tower 232 -60 176 1
start hip 146 76 | torso -78 | hand 205 -12 | foot 151 170
end hand 172 80
@remo_maq arms=ik elbow=1 knee=-1 weight=handle
scene floor 176 | stack 206 176 7 30 | pad 100 124 160 124 8 | line 130 128 130 172 6 | line 120 173.5 140 173.5 5 | pad 147 48 147 104 9 | line 147 76 206 76 5 | lever 196 26 0 0
start hip 120 112 | torso -90 | hand 182 66 | foot 186 170
end hand 132 74
@remo_t <remo_barra notrail landmine=30,172
scene floor 176
@remo_t_maq <remo_apoyo weight=handle landmine=232,170
scene floor 176 | pad 124 88 151 65 10 | line 138 80 138 172 6 | line 116 173.5 166 173.5 5
@remo_unilateral_polea arms=ik elbow=1 knee=-1 weight=handle cable=248,56
scene floor 176 | tower 248 -40 176 1
start hip 148 78 | torso -78 | hand 210 52 | foot 178 170 | foot2 120 170
end hand 140 62
@peso_muerto_sumo view=front arms=ik elbow=1 knee=-1 weight=fbar
scene floor 176
start hip 150 116 | torso -90 | neck 10 | hand 158 154 | foot 198 170
end hip 150 76 | neck 0 | hand 160 116
@pajaros view=front torsolen=34 arms=fk elbow=-1 knee=-1 weight=db
scene floor 176
start hip 150 84 | torso -90 | neck 20 | hand 168 114 | foot 166 170
end hand 230 52
@pajaros_maq <aperturas_maq
start hand 157 26
end hand 228 24
@pajaros_polea <pajaros weight=handle cable=55,166
scene floor 176 | tower 55 -52 176 -1
@curl_inclinado arms=fk elbow=1 knee=-1 weight=db
scene floor 176 | pad 154 126 92 90 8 | pad 152 126 194 126 8 | line 172 130 172 172 6 | line 108 100 108 172 6 | line 98 173.5 118 173.5 5 | line 162 173.5 182 173.5 5
start hip 160 112 | torso 210 | neck -20 | hand 108 146 | foot 215 170 | toe 0
end hand 132 96
@curl_arana arms=fk elbow=1 knee=-1 weight=db
scene floor 176 | pad 124 88 151 65 10 | line 138 80 138 172 6 | line 116 173.5 166 173.5 5
start hip 100 82 | torso -40 | neck 15 | hand 152 110 | foot 86 170
end hand 176 58
@curl_muneca arms=ik elbow=1 knee=-1 weight=db
scene floor 176 | pad 70 134 140 134 8 | line 82 138 82 172 6 | line 128 138 128 172 6
start hip 120 128 | torso -70 | neck 20 | hand 178 126 | foot 172 172
end hand 179 113
@ext_triceps_maq <curl_predicador_maq
start hand 150 52
end hand 177.6 104.1
@sentadilla_sumo view=front arms=ik elbow=1 knee=-1 weight=db
scene floor 176
start hip 150 76 | torso -90 | hand 153 118 | foot 196 170
end hip 150 116 | hand 153 156
@sentadilla_pendular <sentadilla_hack yoke=118
scene floor 176 | line 112 -4 146 168 6 | line 140 172 206 150 6 | line 128 30 92 -20 5 | dot 92 -20 13
start hip 140 78 | torso -100 | hand 134 22 | foot 172 160 | toe -25
end hip 150 128 | torso -82 | hand 148 72
@prensa_horizontal arms=ik elbow=1 knee=-1 sled=0
scene floor 176 | stack 236 176 7 40 | pad 70 142 130 142 8 | line 96 146 96 176 6 | pad 92 140 70 78 8
start hip 110 130 | torso -112 | neck 10 | hand 124 140 | foot 160 104 | toe -90
end foot 200 104
@hip_thrust_maq <hip_thrust weight=handle
scene floor 176 | pad 40 137 100 137 8 | line 55 141 55 172 6 | line 90 141 90 172 6 | line 216 150 216 176 7 | line 200 176 232 176 5 | lever 216 150 18 13
start hand 147 150
end hand 158 121
@abduccion_maq view=front arms=ik elbow=1 knee=-1 legs=fk
scene floor 176 | stack 206 176 7 -10 | pad 150 -10 150 88 30 | pad 122 88 178 88 10 | line 150 88 150 176 6 | line 128 173.5 172 173.5 5 | lever 159 88 0 0 1
start hip 150 80 | torso -90 | hand 176 92 | foot 160 170 | toe 90
end foot 206 164
@aduccion_maq <abduccion_maq
start foot 206 164
end foot 160 170
@abduccion_polea view=front arms=ik elbow=1 knee=-1 legs=fk cable=88,164 cableto=foot
scene floor 176 | tower 88 -40 176 -1
start hip 150 76 | torso -90 | hand 176 80 | hand2 92 40 | foot 162 170 | foot2 138 170 | toe 90 | toe2 90
end foot 214 156
@gemelos_prensa <prensa
start foot 178.3 81.7 | toe -135
end toe -95
@elev_puntas arms=ik elbow=1 knee=-1
scene floor 176 | line 126 -40 126 176 6
start hip 140 76 | torso -90 | hand 143 80 | foot 156 170 | toe 0
end toe -38
@crunch_inverso arms=ik elbow=-1 knee=-1 legs=fk
scene floor 176
start hip 150 164 | torso 180 | hand 152 171 | foot 194 118 | toe -10
end hip 144 150 | torso 195 | foot 140 104 | toe -60
@burpees arms=ik elbow=1 knee=-1
scene floor 176
start hip 140 132 | torso -55 | neck 10 | hand 172 170 | foot 148 170 | toe 0
end hip 103.9 126.3 | torso -20.8 | neck 0 | hand 160 168 | foot 15 160 | toe 115
@crunch_bicicleta arms=ik elbow=1 knee=-1 knee2=-1 legs=fk
scene floor 176
start hip 150 164 | torso 198 | neck 15 | hand 84 138 | hand2 84 138 | foot 176 120 | foot2 238 146 | toe -20 | toe2 -20
end foot 238 146 | foot2 176 120
@plancha_lateral arms=ik elbow=1 knee=-1 static
scene floor 176
start hip 100.7 147.4 | torso -14 | hand 160 76 | hand2 182 171 | foot 8 162 | foot2 8 162 | toe 100 | toe2 100
@elev_piernas_paralelas arms=ik elbow=1 knee=-1 legs=fk
scene floor 176 | line 128 -10 128 176 6 | pad 128 50 190 50 8 | line 186 54 186 176 6
start hip 146 70 | torso -90 | hand 182 46 | foot 150 164 | toe 80
end foot 196 108 | toe 80
@giros_rusos view=front torsolen=44 arms=ik elbow=1 knee=-1 weight=plate
scene floor 176
start hip 150 162 | torso -90 | neck 10 | hand 202 124 | hand2 186 128 | foot 186 146 | foot2 114 146 | toe 60 | toe2 120
end hand 114 128 | hand2 98 124
@lenador view=front arms=ik elbow=-1 knee=-1 weight=fbar cable=254,-44
scene floor 176 | tower 254 -60 176 1
start hip 150 76 | torso -90 | hand 214 -14 | hand2 196 -6 | foot 182 170 | foot2 118 170
end hand 116 112 | hand2 100 118
@pallof arms=ik elbow=1 knee=-1 weight=handle cable=104,40
scene floor 176 | tower 104 -20 176 -1
start hip 150 76 | torso -90 | hand 172 44 | foot 151 170
end hand 210 40
@dead_bug arms=ik elbow=1 knee=-1 legs=fk
scene floor 176
start hip 150 164 | torso 180 | hand 92 100 | hand2 92 100 | foot 196 116 | foot2 196 116 | toe -5 | toe2 -5
end hand 30 152 | foot2 244 152
@paseo_granjero arms=ik elbow=1 knee=-1 knee2=-1 weight=db
scene floor 176
start hip 150 78 | torso -90 | hand 154 136 | foot 182 170 | foot2 124 166 | toe 0 | toe2 30
end foot 124 166 | foot2 182 170 | toe 30 | toe2 0
@cargada arms=ik elbow=1 knee=-1 weight=plate trail
scene floor 176
start hip 108 118 | torso -30 | neck 10 | hand 155 151 | foot 148 170
end hip 146 76 | torso -90 | neck 0 | hand 172 18
@jalon_maq arms=ik elbow=1 knee=-1 weight=handle
scene floor 176 | line 222 18 236 176 8 | line 206 176 252 176 6 | line 222 18 190 176 5 | pad 120 116 172 116 8 | line 146 120 146 176 6 | line 130 173.5 162 173.5 5 | pad 182 92 182 92 14 | lever 222 18 30 15
start hip 145 104 | torso -100 | neck 5 | hand 172 -22 | foot 196 170
end hand 160 50
@ext_triceps_cuerda <ext_triceps weight=rope
@curl_polea_cuerda <curl_polea weight=rope
@patada_gluteo_polea <patada_gluteo cable=212,168 cableto=foot
scene floor 176 | tower 212 0 176 1
@gemelos_maq arms=ik elbow=1 knee=-1 yoke=196 lift=19
scene floor 176 | pad 169 164 212 164 8 | line 190 168 190 176 6 | stack 196 176 7 -40
start hip 157 70 | torso -90 | hand 171 13 | foot 157.1 164.5 | toe -20
end hip 160.4 51 | hand 174.4 -6 | foot 160.4 145.8 | toe 40
@gemelos_m <gemelos weight=db
@dominadas_lastre <dominadas belt
@fondos_lastre <fondos belt
@dominadas_cerradas_lastre <dominadas_cerradas belt
@hiperextensiones_lastre <hiperextensiones weight=plate
@curl_muneca_barra <curl_muneca weight=plate
"""
