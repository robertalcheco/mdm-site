function InitcommonMap(points,authkey)
         {             
             var map = new atlas.Map('siteMap', {
                view: 'Auto',
                 language: 'en-US',
                 authOptions: {
                     authType: 'subscriptionKey',
                     subscriptionKey: authkey
                 }
             });
             map.events.add('ready', function () {

			  /*Create a data source and add it to the map*/
			  
			  var dataSource = new atlas.source.DataSource();
			  map.sources.add(dataSource);
			  var len = points.length;
			  const bounds = [];

			for(var i = 0; i < len; i++) {
				//var point = new atlas.Shape(new atlas.data.Point([points[i].x, points[i].y]));
				 bounds.push([points[i].y, points[i].x]);
				dataSource.add(new atlas.data.Feature(new atlas.data.Point([points[i].x, points[i].y]), {
          label: points[i].label,
		  source : points[i].source
        }));            
			}
			var boundbox =new atlas.data.BoundingBox.fromLatLngs(bounds);
			var centroid = atlas.data.BoundingBox.getCenter(boundbox);
			map.setCamera({
			  center: atlas.data.BoundingBox.getCenter(boundbox),
			  bounds: boundbox,
			  padding: 100
			});
			

			map.layers.add(new atlas.layer.SymbolLayer(dataSource, null, {
				iconOptions: {
					image: [
						'case',
						['get', 'source'], 'pin-red',
						'pin-darkblue'
					] //Hide the icon image.
				},
			  textOptions: {
				//Convert the temperature property of each feature into a string and concatenate "°F".
				textField: ['concat', ['to-string', ['get', 'label']]],

				//Offset the text so that it appears on top of the icon.
				font: ["StandardFont-Bold"],
				offset: [0, -2]
				
			  }
			}));
			map.controls.add(new atlas.control.StyleControl({
                    mapStyles: 'all'
                }), {
                    position: 'top-left'
                });
			});
         }