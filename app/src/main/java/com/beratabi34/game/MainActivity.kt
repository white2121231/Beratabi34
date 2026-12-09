package com.beratabi34.game

import android.app.Activity
import android.os.Bundle
import android.graphics.*
import android.view.MotionEvent
import android.view.View
import kotlin.math.*
import kotlin.random.Random

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(Beratabi34GameView(this))
    }
}

class Beratabi34GameView(context: android.content.Context) : View(context) {

    private val rows = 8
    private val cols = 8
    private val tileTypes = 6
    private val board = Array(rows) { IntArray(cols) }
    private val selected = Point(-1, -1)
    private val rng = Random(System.currentTimeMillis())

    private var boardLeft = 0f
    private var boardTop = 0f
    private var cell = 0f

    private var score = 0
    private var moves = 30
    private var target = 5000
    private var message = "Beratabi34'e hos geldin!"
    private var gameOver = false
    private var won = false

    private val particles = mutableListOf<Particle>()

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG)

    private val colors = intArrayOf(
        Color.rgb(255, 72, 120),
        Color.rgb(255, 193, 7),
        Color.rgb(70, 210, 255),
        Color.rgb(115, 230, 90),
        Color.rgb(180, 110, 255),
        Color.rgb(255, 140, 50)
    )

    init {
        isFocusable = true
        fillBoard()
    }

    private fun fillBoard() {
        score = 0; moves = 30; gameOver = false; won = false
        message = "Hedef: $target puan"
        selected.set(-1, -1)
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                var v: Int
                do { v = rng.nextInt(tileTypes) } while (
                    c >= 2 && board[r][c-1] == v && board[r][c-2] == v ||
                    r >= 2 && board[r-1][c] == v && board[r-2][c] == v
                )
                board[r][c] = v
            }
        }
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        drawBg(canvas)
        calcBoard()
        drawHeader(canvas)
        drawBase(canvas)
        drawTiles(canvas)
        drawParticles(canvas)
        drawFooter(canvas)
        if (gameOver) drawOverlay(canvas)
        updateParticles()
        if (particles.isNotEmpty()) postInvalidateOnAnimation()
    }

    private fun drawBg(canvas: Canvas) {
        bgPaint.shader = LinearGradient(0f, 0f, 0f, height.toFloat(),
            intArrayOf(Color.rgb(60,10,110), Color.rgb(140,35,165), Color.rgb(255,92,145)),
            null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)
        bgPaint.shader = null
        paint.color = Color.argb(28, 255, 255, 255)
        for (i in 0..18) {
            canvas.drawCircle(((i*97) % width).toFloat(), ((i*173) % height).toFloat(), 22f+(i%5)*9f, paint)
        }
    }

    private fun calcBoard() {
        cell = min((width-36f)/cols, (height*0.64f)/rows)
        boardLeft = (width - cell*cols) / 2f
        boardTop = height * 0.22f
    }

    private fun drawHeader(canvas: Canvas) {
        shadowPaint.color = Color.argb(90,0,0,0)
        canvas.drawRoundRect(26f,26f,width-26f,156f,34f,34f,shadowPaint)
        paint.color = Color.argb(210,255,255,255)
        canvas.drawRoundRect(20f,20f,width-20f,148f,34f,34f,paint)

        textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textPaint.textAlign = Paint.Align.CENTER
        textPaint.textSize = 38f
        textPaint.color = Color.rgb(90,20,140)
        canvas.drawText("Beratabi34", width/2f, 67f, textPaint)

        textPaint.textSize = 21f
        textPaint.color = Color.rgb(65,45,90)
        textPaint.textAlign = Paint.Align.LEFT
        canvas.drawText("Puan: $score", 42f, 108f, textPaint)
        textPaint.textAlign = Paint.Align.CENTER
        canvas.drawText("Hedef: $target", width/2f, 108f, textPaint)
        textPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText("Hamle: $moves", width-42f, 108f, textPaint)
        textPaint.textAlign = Paint.Align.CENTER
        textPaint.textSize = 18f
        textPaint.color = Color.rgb(120,55,145)
        canvas.drawText(message, width/2f, 134f, textPaint)
    }

    private fun drawBase(canvas: Canvas) {
        shadowPaint.color = Color.argb(100,0,0,0)
        canvas.drawRoundRect(boardLeft+7f,boardTop+10f,boardLeft+cols*cell+7f,boardTop+rows*cell+10f,32f,32f,shadowPaint)
        paint.color = Color.argb(210,255,255,255)
        canvas.drawRoundRect(boardLeft,boardTop,boardLeft+cols*cell,boardTop+rows*cell,32f,32f,paint)
        paint.color = Color.argb(65,95,35,135)
        for (r in 0 until rows) for (c in 0 until cols)
            canvas.drawRoundRect(boardLeft+c*cell+3f,boardTop+r*cell+3f,boardLeft+(c+1)*cell-3f,boardTop+(r+1)*cell-3f,18f,18f,paint)
    }

    private fun drawTiles(canvas: Canvas) {
        for (r in 0 until rows) for (c in 0 until cols) {
            val t = board[r][c]; if (t<0) continue
            val cx = boardLeft+c*cell+cell/2f; val cy = boardTop+r*cell+cell/2f
            drawCandy(canvas,cx,cy,cell*0.34f,t)
            if (selected.x==c && selected.y==r) {
                strokePaint.style=Paint.Style.STROKE; strokePaint.strokeWidth=6f; strokePaint.color=Color.WHITE
                canvas.drawRoundRect(boardLeft+c*cell+6f,boardTop+r*cell+6f,boardLeft+(c+1)*cell-6f,boardTop+(r+1)*cell-6f,18f,18f,strokePaint)
                strokePaint.style=Paint.Style.FILL
            }
        }
    }

    private fun drawCandy(canvas: Canvas, cx:Float, cy:Float, r:Float, type:Int) {
        shadowPaint.color=Color.argb(80,0,0,0); canvas.drawCircle(cx+4f,cy+5f,r,shadowPaint)
        paint.shader=RadialGradient(cx-r*0.35f,cy-r*0.35f,r*1.35f,lighten(colors[type%colors.size],0.45f),colors[type%colors.size],Shader.TileMode.CLAMP)
        when(type) {
            0 -> canvas.drawCircle(cx,cy,r,paint)
            1 -> canvas.drawRoundRect(cx-r,cy-r,cx+r,cy+r,18f,18f,paint)
            2 -> { val p=Path(); p.moveTo(cx,cy-r); p.lineTo(cx+r,cy); p.lineTo(cx,cy+r); p.lineTo(cx-r,cy); p.close(); canvas.drawPath(p,paint) }
            3 -> canvas.drawOval(cx-r*1.1f,cy-r*0.8f,cx+r*1.1f,cy+r*0.8f,paint)
            4 -> { val p=Path(); for(i in 0..5){val a=Math.toRadians((60*i-30).toDouble()); if(i==0) p.moveTo(cx+cos(a).toFloat()*r,cy+sin(a).toFloat()*r) else p.lineTo(cx+cos(a).toFloat()*r,cy+sin(a).toFloat()*r)}; p.close(); canvas.drawPath(p,paint) }
            else -> canvas.drawRoundRect(cx-r*0.9f,cy-r*1.05f,cx+r*0.9f,cy+r*1.05f,30f,30f,paint)
        }
        paint.shader=null
        paint.color=Color.argb(80,255,255,255); paint.style=Paint.Style.STROKE; paint.strokeWidth=5f
        canvas.drawArc(cx-r*0.7f,cy-r*0.75f,cx+r*0.35f,cy+r*0.35f,200f,85f,false,paint)
        paint.style=Paint.Style.FILL
    }

    private fun drawParticles(canvas: Canvas) {
        for (p in particles) {
            paint.color=Color.argb((255*p.life).toInt().coerceIn(0,255),Color.red(p.color),Color.green(p.color),Color.blue(p.color))
            canvas.drawCircle(p.x,p.y,p.size*p.life,paint)
        }
    }

    private fun updateParticles() {
        val it=particles.iterator(); while(it.hasNext()){val p=it.next(); p.x+=p.vx; p.y+=p.vy; p.vy+=0.25f; p.life-=0.035f; if(p.life<=0f) it.remove()}
    }

    private fun drawFooter(canvas: Canvas) {
        paint.color=Color.argb(190,255,255,255)
        canvas.drawRoundRect(24f,height-105f,width-24f,height-28f,28f,28f,paint)
        textPaint.textAlign=Paint.Align.CENTER; textPaint.typeface=Typeface.create(Typeface.DEFAULT,Typeface.BOLD)
        textPaint.textSize=20f; textPaint.color=Color.rgb(90,20,140)
        canvas.drawText(if(gameOver) "Tekrar icin dokun" else "Yan yana iki sekli kaydir", width/2f, height-58f, textPaint)
    }

    private fun drawOverlay(canvas: Canvas) {
        paint.color=Color.argb(185,25,5,45); canvas.drawRect(0f,0f,width.toFloat(),height.toFloat(),paint)
        paint.color=Color.WHITE; canvas.drawRoundRect(42f,height/2f-125f,width-42f,height/2f+125f,36f,36f,paint)
        textPaint.textAlign=Paint.Align.CENTER; textPaint.typeface=Typeface.create(Typeface.DEFAULT,Typeface.BOLD)
        textPaint.textSize=34f; textPaint.color=if(won) Color.rgb(55,170,80) else Color.rgb(220,60,90)
        canvas.drawText(if(won) "Kazandin!" else "Hamle Bitti", width/2f, height/2f-45f, textPaint)
        textPaint.textSize=22f; textPaint.color=Color.rgb(75,45,95)
        canvas.drawText("Puan: $score", width/2f, height/2f+2f, textPaint)
        canvas.drawText("Tekrar oynamak icin dokun", width/2f, height/2f+50f, textPaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action != MotionEvent.ACTION_DOWN) return true
        if (gameOver) { fillBoard(); return true }
        val c = ((event.x-boardLeft)/cell).toInt()
        val r = ((event.y-boardTop)/cell).toInt()
        if (r !in 0 until rows || c !in 0 until cols) { selected.set(-1,-1); invalidate(); return true }
        if (selected.x==-1) { selected.set(c,r); message="Ikinci sekli sec"; invalidate(); return true }
        if (selected.x==c && selected.y==r) { selected.set(-1,-1); message="Iptal"; invalidate(); return true }
        if (abs(selected.x-c)+abs(selected.y-r)!=1) { selected.set(c,r); message="Yanindaki sekli sec"; invalidate(); return true }
        swap(selected.y,selected.x,r,c)
        if (findMatches().isEmpty()) { swap(selected.y,selected.x,r,c); message="Eslесme yok"; selected.set(-1,-1); invalidate(); return true }
        moves--; selected.set(-1,-1); resolveMatches()
        if (score>=target) { won=true; gameOver=true } else if (moves<=0) { gameOver=true }
        invalidate(); return true
    }

    private fun swap(r1:Int,c1:Int,r2:Int,c2:Int) { val t=board[r1][c1]; board[r1][c1]=board[r2][c2]; board[r2][c2]=t }

    private fun findMatches(): List<List<Point>> {
        val res = mutableListOf<List<Point>>()
        for (r in 0 until rows) { var c=0; while(c<cols){ val t=board[r][c]; if(t<0){c++;continue}; val s=c; while(c+1<cols&&board[r][c+1]==t) c++; if(c-s+1>=3) res.add((s..c).map{Point(it,r)}); c++ } }
        for (c in 0 until cols) { var r=0; while(r<rows){ val t=board[r][c]; if(t<0){r++;continue}; val s=r; while(r+1<rows&&board[r+1][c]==t) r++; if(r-s+1>=3) res.add((s..r).map{Point(c,it)}); r++ } }
        return res
    }

    private fun resolveMatches() {
        var chain=0
        while(true) {
            val matches=findMatches(); if(matches.isEmpty()) break; chain++
            val remove=mutableSetOf<Point>()
            for (m in matches) {
                remove.addAll(m)
                if(m.size>=4){ if(m.map{it.y}.distinct().size==1) for(c in 0 until cols) remove.add(Point(c,m.first().y)) else for(r in 0 until rows) remove.add(Point(m.first().x,r)) }
                if(m.size>=5){ val mid=m[m.size/2]; for(dr in -1..1) for(dc in -1..1){ val nr=mid.y+dr; val nc=mid.x+dc; if(nr in 0 until rows&&nc in 0 until cols) remove.add(Point(nc,nr)) } }
            }
            for(p in remove){ val t=board[p.y][p.x]; if(t>=0) spawnParticles(boardLeft+p.x*cell+cell/2f,boardTop+p.y*cell+cell/2f,colors[t%colors.size]); board[p.y][p.x]=-1 }
            score+=remove.size*100*chain; message=if(chain>1) "Kombo x$chain!" else "${remove.size} patladi!"
            collapse()
        }
    }

    private fun collapse() {
        for(c in 0 until cols){ var w=rows-1; for(r in rows-1 downTo 0){ if(board[r][c]>=0){board[w][c]=board[r][c]; if(w!=r) board[r][c]=-1; w--} }; while(w>=0){board[w][c]=rng.nextInt(tileTypes); w--} }
    }

    private fun spawnParticles(cx:Float,cy:Float,color:Int) {
        repeat(12){ val a=rng.nextFloat()*Math.PI.toFloat()*2f; val s=2f+rng.nextFloat()*7f; particles.add(Particle(cx,cy,cos(a)*s,sin(a)*s,1f,5f+rng.nextFloat()*6f,color)) }
    }

    private fun lighten(color:Int,amount:Float): Int = Color.rgb(
        (Color.red(color)+(255-Color.red(color))*amount).toInt().coerceIn(0,255),
        (Color.green(color)+(255-Color.green(color))*amount).toInt().coerceIn(0,255),
        (Color.blue(color)+(255-Color.blue(color))*amount).toInt().coerceIn(0,255)
    )

    data class Particle(var x:Float,var y:Float,var vx:Float,var vy:Float,var life:Float,var size:Float,var color:Int)
}
