

		var canvas , ctx,canvasforimg,ctximg;
		var printscal=3.0;
		//var height = (120*printscal);
		
// to generate ECG Strip
function savePageFimalImage_ECG_Strip(b){

            				canvas=document.createElement("canvas");
            				//canvas.width=2980;
            				canvas.width=2000;
            				//canvas.height=10000;
            				canvas.height=8100;
            				ctx=canvas.getContext('2d');
            				canvasforimg=document.createElement("canvas");
            				canvasforimg.width=2000;
                            //canvasforimg.height=10000;
                            canvasforimg.height=8100;

            				ctximg=canvasforimg.getContext('2d');

                        // ankitdata=array60;
            			savecanvas(function(data){

            				$('#base64Img').attr('src',data);

            				Android.onButtonClick(data);
            			},b);


        }
function setbackGround(callback) {
			 var img = new Image();
			img.src="data:image/png;base64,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";
			img.onload = function () {
				ctximg.drawImage(img, 0, 0, canvasforimg.width, canvasforimg.height);

					
					callback(canvasforimg.toDataURL())
			 };
}
var secondStart = 1000;
	function  _initImage() {
        var leadName = ["I", "II", "III", "aVR", "aVL", "aVF", "V1", "V2", "V3", "V4", "V5", "V6"];
        var contextObjectImgListLc = []
        var horizontal = 1
        var widthCan = canvas.width / horizontal;
        //var height = (270*printscal);
        var height = (220*printscal);
        var fromtop = 300;
        var margin = (15*printscal);
        ctx.clearRect(0, 0, canvas.width, canvas.height);
        ctximg.clearRect(0, 0, canvas.width, canvas.height);
        var firstWidth = widthCan/2 - 50;
        var secondWidth =  widthCan - 50;

        var map = [
            {key: 1, opx: 2, fromtop: 200, end: (1 * secondWidth)},
            {key: 1, opx: 2, fromtop: (fromtop + 1 * height), end: (1 * secondWidth)},
           // {key: 1, opx: 2, fromtop: (fromtop + 1 * height), end: (1 * widthCan)},
           
            {key: 1, opx: 2, fromtop: (fromtop + 2 * height), end: (1 * secondWidth)},
            {key: 1, opx: 2, fromtop: (fromtop + 3 * height), end: (1 * secondWidth)},
			
			{key: 1, opx: 2, fromtop: (fromtop + 4 * height), end: (1 * secondWidth)},
            {key: 1, opx: 2, fromtop: (fromtop + 5 * height), end: (1 * secondWidth)},

			{key: 1, opx: 2, fromtop: (fromtop + 6 * height), end: (1 * secondWidth)},
            {key: 1, opx: 2, fromtop: (fromtop + 7 * height), end: (1 * secondWidth)},

			{key: 1, opx: 2, fromtop: (fromtop + 8 * height), end: (1 * secondWidth)},
            {key: 1, opx: 2, fromtop: (fromtop + 9 * height), end: (1 * secondWidth)},

			{key: 1, opx: 2, fromtop: (fromtop + 10 * height), end: (1 * secondWidth)},
            {key: 1, opx: 2  , fromtop: (fromtop + 11 * height), end: (1 * secondWidth)},

			//{key: 1, opx: (2 * widthCan + margin), fromtop: (fromtop + 12 * height), end: (canvas.width)},
        ];              
        py = (10 * height + (380*printscal))
        // draw STD
		/*ctx.beginPath();
        ctx.lineJoin = "round";
        ctx.strokeStyle = '#000';
        ctx.lineWidth = 20;
      
        ctx.moveTo(4*printscal, py);
       ctx.lineTo(4*printscal, py-(45*printscal));
        ctx.lineTo(22*printscal, py-(45*printscal));
        ctx.lineTo(22*printscal, py);
      
        ctx.stroke();*/
		
		
       for (var i = 0; i < 12; i++) {
            var o = map[i];
            //contextObjectImgListLc.push(new module.exports.getContextObject(opx, widthCan, widthCan, height, 0, height * 0.8, opx, height * 0.65, 3, 5, 0, 1, leadName[i], fromtop, true, true));
            contextObjectImgListLc.push(new getContextObject(o.opx, o.end, widthCan, height, 0, height * 0.8, o.opx, height * 0.65, 3, 5, 0, 1, leadName[i], o.fromtop, true, true));
        }
		//var o = map[12];
		//contextObjectImgListLc.push(new getContextObject(o.opx, o.end, widthCan, height, 0, height * 0.8, o.opx, 2460, 3, 5, 0, 1, leadName[i], o.fromtop, true, true));
        return contextObjectImgListLc;
    }     
    function writebase64incanvas (callback, base64) {	
        
		img = new Image;
        img.src = base64;
		
		img.onload = function () {
				ctximg.drawImage(img, 0, 0, canvas.width, canvas.height);
				//callback(canvasforimg.toDataURL('image/jpeg',1.0));
				callback(canvasforimg.toDataURL('image/jpeg',0.5));
			 };
        
		
    }
    function getContextObject (start, end, width, height, px, py, opx, opy, speed, scanBarWidth, counter, currentsample, name, fromTop, newCon, isstart) {
        this.start = start;
        this.end = end;
        this.w = width;
        this.h = height;
        this.px = px;
        this.py = py;
        this.opx = opx;
        this.opy = opy;
        this.speed = speed;
        this.scanBarWidth = scanBarWidth;
        this.counter = counter;
        this.currentsample = currentsample;
        this.name = name;
        this.fromTop = fromTop;
        this.newCon = newCon;
        this.isstart = isstart
    }
    function savecanvas (callback, _5000data) {
			//debugger;
			var horizontal = 2
			var widthCan = canvas.width / horizontal;
			var margin = (15*printscal);

			
				var contextObjectlistIm = _initImage();
			    var data =JSON.parse(_5000data);

				//var data =_5000data;
               // console.log("data.lenght :: "+data.length)
				for (var i = 0; i < data.length; i++) {
					var _12LeadObjectIm = JSON.stringify(data[i]).replace("]","").replace("[","").replace("\"","").split(",");
					//var _12LeadObjectIm = data[i].split(",");
					//console.log("_12LeadObjectIm:::"+_12LeadObjectIm+"  _12LeadObjectIm.length::"+_12LeadObjectIm.length);

					drowCanvasIm(_12LeadObjectIm, contextObjectlistIm, i);
				}
				
			ctx.clearRect(0, 0, 10, 3400* printscal);
           // ctx.clearRect((widthCan + margin) - 10, 0, 13, 600*printscal);
           // ctx.clearRect((2 * widthCan + margin) - 10, 0, 13, 300*printscal);
           // ctx.clearRect((3 * widthCan + margin) - 10, 0, 13, 300*printscal);
				//ctx.stroke();
				//ctx.font = "35px Verdana";
				//ctx.fillStyle = '#000';
				//ctx.fillText("STD", 10*printscal, py+40);
				setbackGround(function (data) {
					writebase64incanvas(function (dataofmarge) {
						callback(dataofmarge);
					}, canvas.toDataURL());
				});

		
        

    }
     function drowCanvasIm(_12LeadObject, contextObjectlistIm, i) {
        if (_12LeadObject != null) {
            
                for (var i = 0; i < _12LeadObject.length; i++) {
                    if (contextObjectlistIm[i].opx < contextObjectlistIm[i].end) {
                        loopImage(contextObjectlistIm[i], parseFloat(_12LeadObject[i]), true);
                    }
                }
            
           // contextObjectlistIm[12].w = contextObjectlistIm[12].w * 3;
           /* if (contextObjectlistIm[12].opx < contextObjectlistIm[12].end) {
				
                loopImage(contextObjectlistIm[12], parseFloat(_12LeadObject[2]), true);
            }*/


        }
    }
	
	function loopImage(drow, pyObject, islastLead) {



        if (drow != undefined) {
            if (drow.newCon == true) {
                drow.px = drow.start
                drow.opx = drow.start
                drow.counter = drow.start;
                drow.newCon = false;
                drow.py = pyObject + drow.fromTop;
                ctx.beginPath();
                // ctx.lineCap="round";
                ctx.lineJoin = "round";
                ctx.font = "120px Verdana bold";
                ctx.fillStyle = '#000';
                ctx.fillText(drow.name, drow.start + 5, drow.fromTop + 50);
            } else {
                drow.px = drow.counter;
                drow.py = (pyObject*printscal) + drow.fromTop;//add data to float graph vertical                        
               
                ctx.beginPath();
                ctx.moveTo(drow.opx, drow.opy);
                //ctx.lineWidth = 12;
                ctx.lineWidth = 8;
                ctx.lineTo(drow.px, drow.py);
                if(drow.opx == secondStart){
                    ctx.strokeStyle = '#FFF';
                }else{
                    ctx.strokeStyle = '#000';
                }

               // ctx.fillText(drow.name, drow.start + 5, drow.fromTop + 30);
                ctx.stroke();
                drow.opx = drow.px;
                drow.opy = drow.py;                
                if (drow.opx > drow.end) {
                    //console.log("if::::"+JSON.stringify(drow))
                   // drow.px = drow.start - 8;
                  //  drow.opx = drow.start - 8;
                   // drow.counter = drow.start - 8;
                    console.log("i am end")
                    return false;
                } else {
                    drow.counter = drow.counter + (0.45 *printscal);
                }
                drow.currentsample++;
            }
        }

        return drow;
    }
     
