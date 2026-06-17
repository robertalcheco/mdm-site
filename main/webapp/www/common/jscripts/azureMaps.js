function initMap(x, y,authkey) {
	var map = new atlas.Map('myMap', {
		center: [x, y],
		zoom: 15,
		language: 'en-US',
		authOptions: {
			authType: 'subscriptionKey',
			subscriptionKey: authkey
		}
	});
	map.events.add('ready', function() {

		/*Create a data source and add it to the map*/
		var dataSource = new atlas.source.DataSource();
		map.sources.add(dataSource);
		var point = new atlas.Shape(new atlas.data.Point([x, y]));
		//Add the symbol to the data source.
		dataSource.add([point]);

		/* Gets co-ordinates of clicked location*/
		/*map.events.add('click', function(e) {
			 Update the position of the point feature to where the user clicked on the map. 
			point.setCoordinates(e.position);
		});*/

		//Create a symbol layer using the data source and add it to the map
		map.layers.add(new atlas.layer.SymbolLayer(dataSource, null));
		map.controls.add(new atlas.control.StyleControl({
                    mapStyles: 'all'
                }), {
                    position: 'top-left'
                });
		
	});
}