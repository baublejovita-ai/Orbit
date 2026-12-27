extends Node3D

var oxygen := 100.0
var eva := false
var maker := false
var aircraft_active := false
var astronaut: Node3D
var capsule: Node3D
var aircraft: Node3D
var camera: Camera3D
var pivot: Node3D
var meter: ProgressBar
var status: Label
var eva_btn: Button
var maker_btn: Button
var plane_btn: Button
var yaw := 0.0
var pitch := -0.2
var distance := 16.0
var last_drag := Vector2.ZERO

func _ready() -> void:
	_make_environment()
	_make_surface()
	_make_capsule()
	_make_astronaut()
	_make_aircraft()
	_make_camera()
	_make_ui()

func _process(delta: float) -> void:
	if eva:
		oxygen = maxf(0.0, oxygen - delta * 4.0)
		if oxygen <= 0.0:
			eva = false
			status.text = "OXYGEN EMPTY — EVA STOPPED"
	elif maker and astronaut.global_position.distance_to(capsule.global_position) < 4.0:
		oxygen = minf(100.0, oxygen + delta * 18.0)
	meter.value = oxygen
	meter.modulate = Color(1,0.3,0.2) if oxygen < 25.0 else Color(0.35,0.8,1)
	eva_btn.text = "Return to capsule" if eva else "Begin spacewalk"
	maker_btn.text = "Oxygen maker: ON" if maker else "Oxygen maker: OFF"

func _make_environment() -> void:
	var w := WorldEnvironment.new()
	var e := Environment.new()
	e.background_mode = Environment.BG_SKY
	e.sky = Sky.new()
	var s := ProceduralSkyMaterial.new()
	s.sky_top_color = Color(0.004,0.008,0.035)
	s.sky_horizon_color = Color(0.025,0.035,0.08)
	s.ground_bottom_color = Color(0.005,0.008,0.02)
	s.ground_horizon_color = Color(0.02,0.025,0.05)
	e.sky.sky_material = s
	e.ambient_light_source = Environment.AMBIENT_SOURCE_COLOR
	e.ambient_light_color = Color(0.35,0.4,0.58)
	e.ambient_light_energy = 0.65
	w.environment = e
	add_child(w)
	var sun := DirectionalLight3D.new()
	sun.rotation_degrees = Vector3(-42,-28,0)
	sun.light_energy = 2.0
	add_child(sun)
	_sphere("Planet",3.4,Vector3(-15,8,-38),Color(0.12,0.3,0.62))
	var rng := RandomNumberGenerator.new()
	rng.seed = 1234
	for i in range(160):
		_sphere("Star",0.035,Vector3(rng.randf_range(-65,65),rng.randf_range(8,50),rng.randf_range(-80,-25)),Color(0.7,0.82,1))
	for i in range(42):
		var rock := _sphere("Lunar rock",rng.randf_range(0.12,0.5),Vector3(rng.randf_range(-26,26),0.02,rng.randf_range(-26,26)),Color(0.28,0.29,0.31))
		rock.scale.y = rng.randf_range(0.4,0.9)
	var ground := MeshInstance3D.new()
	var pm := PlaneMesh.new()
	pm.size = Vector2(180,180)
	ground.mesh = pm
	ground.position.y = -0.18
	ground.material_override = _mat(Color(0.24,0.25,0.27))
	add_child(ground)

func _make_capsule() -> void:
	capsule = Node3D.new()
	capsule.name = "Crew Capsule"
	add_child(capsule)
	_part(capsule,"Main pressure hull",_cylinder(0.9,1.5),Vector3(0,1.1,0),Color(0.78,0.82,0.88))
	_part(capsule,"Nose cone",_sphere_mesh(0.72),Vector3(0,2.0,0),Color(0.9,0.92,0.96))
	_part(capsule,"Dark glass viewport",_sphere_mesh(0.32),Vector3(0,1.78,0.58),Color(0.025,0.12,0.2))
	_part(capsule,"Heat shield",_cylinder(1.0,0.22),Vector3(0,0.32,0),Color(0.22,0.23,0.25))
	_part(capsule,"Oxygen maker",_box(Vector3(0.55,0.72,0.48)),Vector3(1.08,0.95,0),Color(0.12,0.52,0.65))
	for side in [-1.0,1.0]:
		_part(capsule,"Landing strut",_cylinder(0.055,0.9),Vector3(side*0.55,0.38,0),Color(0.7,0.73,0.78))

func _make_astronaut() -> void:
	astronaut = Node3D.new()
	astronaut.name = "Astronaut"
	astronaut.position = Vector3(2.4,0,1)
	add_child(astronaut)
	_part(astronaut,"Suit torso",_capsule_mesh(0.4,0.9),Vector3(0,1,0),Color(0.84,0.87,0.9))
	_part(astronaut,"Helmet",_sphere_mesh(0.36),Vector3(0,1.72,0),Color(0.88,0.92,0.96))
	_part(astronaut,"Reflective visor",_sphere_mesh(0.25),Vector3(0,1.73,0.2),Color(0.02,0.1,0.18))
	_part(astronaut,"Life support pack",_box(Vector3(0.5,0.7,0.28)),Vector3(0,1.05,-0.3),Color(0.12,0.4,0.52))
	for side in [-1.0,1.0]:
		_part(astronaut,"Arm",_capsule_mesh(0.13,0.62),Vector3(side*0.42,1.02,0),Color(0.78,0.82,0.87))
		_part(astronaut,"Leg",_capsule_mesh(0.15,0.68),Vector3(side*0.18,0.36,0),Color(0.72,0.76,0.82))

func _make_aircraft() -> void:
	aircraft = Node3D.new()
	aircraft.name = "Orbital Utility Aircraft"
	aircraft.position = Vector3(7,0,-3)
	aircraft.rotation.y = -0.4
	add_child(aircraft)
	_part(aircraft,"Fuselage",_capsule_mesh(0.36,3.8),Vector3(0,0.95,0),Color(0.72,0.78,0.84),Vector3(PI/2,0,0))
	_part(aircraft,"Cockpit canopy",_sphere_mesh(0.5),Vector3(0,1.12,-0.62),Color(0.03,0.17,0.28))
	_part(aircraft,"Left wing",_box(Vector3(4,0.12,1)),Vector3(-1.35,0.9,0.1),Color(0.62,0.68,0.75))
	_part(aircraft,"Right wing",_box(Vector3(4,0.12,1)),Vector3(1.35,0.9,0.1),Color(0.62,0.68,0.75))
	_part(aircraft,"Tailplane",_box(Vector3(1.4,0.12,0.65)),Vector3(0,1.15,1.45),Color(0.62,0.68,0.75))
	# Inert decorative pods only.
	for side in [-1.0,1.0]:
		_part(aircraft,"Decorative utility pod",_cylinder(0.15,1.1),Vector3(side*1.7,0.58,0.15),Color(0.4,0.46,0.53),Vector3(PI/2,0,0))

func _make_camera() -> void:
	pivot = Node3D.new()
	pivot.position = Vector3(0,1.4,0)
	add_child(pivot)
	camera = Camera3D.new()
	camera.current = true
	pivot.add_child(camera)
	_update_camera()

func _make_ui() -> void:
	var layer := CanvasLayer.new()
	add_child(layer)
	var panel := PanelContainer.new()
	panel.position = Vector2(18,18)
	panel.custom_minimum_size = Vector2(285,145)
	layer.add_child(panel)
	var col := VBoxContainer.new()
	panel.add_child(col)
	var title := Label.new()
	title.text = "ORBIT  /  EVA SYSTEMS"
	title.add_theme_font_size_override("font_size",19)
	col.add_child(title)
	status = Label.new()
	status.text = "SYSTEMS NOMINAL"
	col.add_child(status)
	meter = ProgressBar.new()
	meter.max_value = 100
	meter.value = 100
	meter.show_percentage = false
	col.add_child(meter)
	var telemetry := Label.new()
	telemetry.text = "OXYGEN  100%   •   ALT  0.8 km"
	col.add_child(telemetry)
	var buttons := VBoxContainer.new()
	buttons.position = Vector2(18,178)
	buttons.custom_minimum_size = Vector2(285,180)
	layer.add_child(buttons)
	eva_btn = Button.new()
	eva_btn.text = "Begin spacewalk"
	eva_btn.pressed.connect(_toggle_eva)
	buttons.add_child(eva_btn)
	maker_btn = Button.new()
	maker_btn.text = "Oxygen maker: OFF"
	maker_btn.pressed.connect(_toggle_maker)
	buttons.add_child(maker_btn)
	plane_btn = Button.new()
	plane_btn.text = "Launch utility aircraft"
	plane_btn.pressed.connect(_toggle_aircraft)
	buttons.add_child(plane_btn)
	var hint := Label.new()
	hint.text = "Drag to orbit camera • Scroll to zoom\nReturn to the capsule to refill."
	buttons.add_child(hint)

func _toggle_eva() -> void:
	if eva:
		eva = false
		if astronaut.global_position.distance_to(capsule.global_position) < 4.0:
			oxygen = minf(100.0,oxygen+12.0)
			status.text = "DOCKED — OXYGEN RECOVERING"
		else:
			status.text = "RETURN TO THE CAPSULE TO REFILL"
	else:
		if oxygen <= 0.0:
			status.text = "OXYGEN EMPTY"
			return
		eva = true
		status.text = "EVA ACTIVE — OXYGEN DEPLETING"

func _toggle_maker() -> void:
	maker = not maker
	status.text = "OXYGEN MAKER ACTIVE" if maker else "OXYGEN MAKER STANDBY"

func _toggle_aircraft() -> void:
	aircraft_active = not aircraft_active
	plane_btn.text = "Return utility aircraft" if aircraft_active else "Launch utility aircraft"
	status.text = "AIRCRAFT FLIGHT TEST" if aircraft_active else "AIRCRAFT PARKED"
	var destination := Vector3(7,5,-12) if aircraft_active else Vector3(7,0,-3)
	var tw := create_tween()
	tw.tween_property(aircraft,"position",destination,2.0)

func _sphere(label: String,radius: float,pos: Vector3,color: Color) -> MeshInstance3D:
	var n := MeshInstance3D.new()
	n.name = label
	var m := SphereMesh.new()
	m.radius = radius
	m.height = radius*2
	m.radial_segments = 20
	m.rings = 12
	n.mesh = m
	n.position = pos
	n.material_override = _mat(color)
	add_child(n)
	return n

func _sphere_mesh(radius: float) -> SphereMesh:
	var m := SphereMesh.new()
	m.radius = radius
	m.height = radius*2
	m.radial_segments = 24
	m.rings = 16
	return m

func _cylinder(radius: float,height: float) -> CylinderMesh:
	var m := CylinderMesh.new()
	m.top_radius = radius
	m.bottom_radius = radius
	m.height = height
	return m

func _capsule_mesh(radius: float,height: float) -> CapsuleMesh:
	var m := CapsuleMesh.new()
	m.radius = radius
	m.height = height
	return m

func _box(size: Vector3) -> BoxMesh:
	var m := BoxMesh.new()
	m.size = size
	return m

func _mat(color: Color) -> StandardMaterial3D:
	var m := StandardMaterial3D.new()
	m.albedo_color = color
	m.metallic = 0.28
	m.roughness = 0.48
	return m

func _part(parent: Node3D,label: String,mesh: Mesh,pos: Vector3,color: Color,rot: Vector3=Vector3.ZERO) -> void:
	var n := MeshInstance3D.new()
	n.name = label
	n.mesh = mesh
	n.position = pos
	n.rotation = rot
	n.material_override = _mat(color)
	parent.add_child(n)

func _update_camera() -> void:
	if not camera:
		return
	pivot.rotation = Vector3(pitch,yaw,0)
	camera.position = Vector3(0,2,distance)
	camera.look_at_from_position(camera.position,Vector3.ZERO,Vector3.UP)

func _input(event: InputEvent) -> void:
	if event is InputEventMouseButton:
		if event.button_index == MOUSE_BUTTON_LEFT:
			last_drag = event.position if event.pressed else Vector2.ZERO
		elif event.pressed and event.button_index == MOUSE_BUTTON_WHEEL_UP:
			distance = maxf(7,distance-1)
		elif event.pressed and event.button_index == MOUSE_BUTTON_WHEEL_DOWN:
			distance = minf(32,distance+1)
	elif event is InputEventMouseMotion and Input.is_mouse_button_pressed(MOUSE_BUTTON_LEFT):
		var d := event.position-last_drag
		last_drag = event.position
		yaw -= d.x*0.006
		pitch = clampf(pitch-d.y*0.004,-1,0.35)
	elif event is InputEventScreenTouch:
		last_drag = event.position if event.pressed else Vector2.ZERO
	elif event is InputEventScreenDrag:
		var d := event.position-last_drag
		last_drag = event.position
		yaw -= d.x*0.006
		pitch = clampf(pitch-d.y*0.004,-1,0.35)
	_update_camera()
