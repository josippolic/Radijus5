import java.awt.*
import java.awt.geom.Point2D
import java.awt.image.BufferedImage
import javax.imageio.ImageIO
import javax.swing.*
import kotlin.math.*
import java.io.File

class TrokutApp : JFrame() {
    private val t1xField = JTextField(5)
    private val t1yField = JTextField(5)
    private val t2xField = JTextField(5)
    private val t2yField = JTextField(5)
    private val t3xField = JTextField(5)
    private val t3yField = JTextField(5)
    private val areaLabel = JLabel("Površina: ")
    private val sidesLabel = JLabel("Stranice: ")
    private val anglesLabel = JLabel("Kutevi: ")
    private val rLabel = JLabel("Opisan krug R: ")
    private val rInLabel = JLabel("Upisan krug r: ")
    private val gridSizeBox = JComboBox(
        arrayOf("10x10", "15x15", "20x20", "25x25", "30x30", "35x35", "40x40", "45x45", "50x50")
    )
    private val drawPanel = DrawPanel()

    private var x1 = 0.0
    private var y1 = 0.0
    private var x2 = 0.0
    private var y2 = 0.0
    private var x3 = 0.0
    private var y3 = 0.0
    private var shouldDraw = false
    private var gridCount = 10

    private var sideA = 0.0
    private var sideB = 0.0
    private var sideC = 0.0
    private var angleA = 0.0
    private var angleB = 0.0
    private var angleC = 0.0

    private var inCenter = Point2D.Double(0.0, 0.0)
    private var circumCenter = Point2D.Double(0.0, 0.0)
    private var r = 0.0
    private var rIn = 0.0

    init {
        title = "Trokut - površina, stranice, kutovi i krugovi"
        defaultCloseOperation = EXIT_ON_CLOSE
        setSize(900, 720)
        setLocationRelativeTo(null)
        layout = BorderLayout()

        val inputPanel = JPanel(GridLayout(6, 1))

        val row1 = JPanel(FlowLayout(FlowLayout.CENTER)).apply {
            add(JLabel("T1x:")); add(t1xField)
            add(JLabel("T1y:")); add(t1yField)
            add(JLabel("T2x:")); add(t2xField)
            add(JLabel("T2y:")); add(t2yField)
            add(JLabel("T3x:")); add(t3xField)
            add(JLabel("T3y:")); add(t3yField)
        }

        val row2 = JPanel(FlowLayout(FlowLayout.CENTER)).apply {
            add(JLabel("Veličina mreže:"))
            gridSizeBox.selectedItem = "10x10"
            add(gridSizeBox)
        }

        val row3 = JPanel(FlowLayout(FlowLayout.CENTER)).apply {
            val izracunajBtn = JButton("Izračunaj")
            val resetBtn = JButton("Reset")
            val spremiBtn = JButton("Spremi sliku")
            val izlazBtn = JButton("Izlaz")
            add(izracunajBtn)
            add(resetBtn)
            add(spremiBtn)
            add(izlazBtn)
            izracunajBtn.addActionListener { izracunaj() }
            resetBtn.addActionListener { reset() }
            spremiBtn.addActionListener { spremiSliku() }
            izlazBtn.addActionListener { System.exit(0) }
        }

        val row4 = JPanel(FlowLayout(FlowLayout.CENTER)).apply {
            add(areaLabel)
            add(sidesLabel)
        }

        val row5 = JPanel(FlowLayout(FlowLayout.CENTER)).apply {
            add(anglesLabel)
        }

        val row6 = JPanel(FlowLayout(FlowLayout.CENTER)).apply {
            add(rLabel)
            add(rInLabel)
        }

        inputPanel.add(row1)
        inputPanel.add(row2)
        inputPanel.add(row3)
        inputPanel.add(row4)
        inputPanel.add(row5)
        inputPanel.add(row6)

        add(inputPanel, BorderLayout.NORTH)
        add(drawPanel, BorderLayout.CENTER)

        gridSizeBox.addActionListener {
            val selected = gridSizeBox.selectedItem as String
            gridCount = selected.split("x")[0].toInt()
            drawPanel.repaint()
        }
    }

    private fun izracunaj() {
        try {
            x1 = t1xField.text.toDouble()
            y1 = t1yField.text.toDouble()
            x2 = t2xField.text.toDouble()
            y2 = t2yField.text.toDouble()
            x3 = t3xField.text.toDouble()
            y3 = t3yField.text.toDouble()

            val distA = distance(x2, y2, x3, y3)
            val distB = distance(x1, y1, x3, y3)
            val distC = distance(x1, y1, x2, y2)

            val sides = listOf(
                Pair("a", distA),
                Pair("b", distB),
                Pair("c", distC)
            ).sortedByDescending { it.second }

            sideC = sides[0].second
            sideA = sides[1].second
            sideB = sides[2].second

            val area = abs(
                (x1 * (y2 - y3) +
                        x2 * (y3 - y1) +
                        x3 * (y1 - y2)) / 2.0
            )

            angleA = acos(((sideB.pow(2) + sideC.pow(2) - sideA.pow(2)) / (2 * sideB * sideC))).toDegrees()
            angleB = acos(((sideA.pow(2) + sideC.pow(2) - sideB.pow(2)) / (2 * sideA * sideC))).toDegrees()
            angleC = 180.0 - angleA - angleB

            circumCenter = calculateCircumcenter(x1, y1, x2, y2, x3, y3)
            r = sideA * sideB * sideC / (4.0 * area)

            rIn = 2 * area / (sideA + sideB + sideC)
            inCenter = calculateIncenter(x1, y1, x2, y2, x3, y3, distA, distB, distC)

            areaLabel.text = "Površina: %.2f".format(area)
            sidesLabel.text = "Stranice: a=%.2f, b=%.2f, c=%.2f (c je najduža)".format(sideA, sideB, sideC)
            anglesLabel.text = "Kutevi: ∠A=%.1f°, ∠B=%.1f°, ∠C=%.1f°".format(angleA, angleB, angleC)
            rLabel.text = "Opisan krug R: %.2f, Središte: (%.2f, %.2f)".format(r, circumCenter.x, circumCenter.y)
            rInLabel.text = "Upisan krug r: %.2f, Središte: (%.2f, %.2f)".format(rIn, inCenter.x, inCenter.y)

            shouldDraw = true
            drawPanel.repaint()
        } catch (e: NumberFormatException) {
            JOptionPane.showMessageDialog(this, "Unesite ispravne brojeve (decimalni su dozvoljeni).")
        }
    }

    private fun reset() {
        t1xField.text = ""
        t1yField.text = ""
        t2xField.text = ""
        t2yField.text = ""
        t3xField.text = ""
        t3yField.text = ""
        areaLabel.text = "Površina: "
        sidesLabel.text = "Stranice: "
        anglesLabel.text = "Kutevi: "
        rLabel.text = "Opisan krug R: "
        rInLabel.text = "Upisan krug r: "
        gridCount = 10
        gridSizeBox.selectedItem = "10x10"
        shouldDraw = false
        drawPanel.repaint()
    }

    private fun spremiSliku() {
        try {
            val image = BufferedImage(drawPanel.width, drawPanel.height, BufferedImage.TYPE_INT_ARGB)
            val g2 = image.createGraphics()
            drawPanel.paint(g2)
            g2.dispose()

            var counter = 1
            var file: File
            do {
                file = File("slika$counter.png")
                counter++
            } while (file.exists())

            ImageIO.write(image, "png", file)
            JOptionPane.showMessageDialog(this, "Slika je spremljena u: ${file.absolutePath}")
        } catch (e: Exception) {
            JOptionPane.showMessageDialog(this, "Greška pri spremanju slike: ${e.message}")
        }
    }

    private fun distance(x1: Double, y1: Double, x2: Double, y2: Double): Double =
        sqrt((x2 - x1).pow(2) + (y2 - y1).pow(2))

    private fun Double.toDegrees(): Double = this * (180 / Math.PI)

    private fun calculateCircumcenter(x1: Double, y1: Double, x2: Double, y2: Double, x3: Double, y3: Double): Point2D.Double {
        val d = 2 * (x1 * (y2 - y3) +
                x2 * (y3 - y1) +
                x3 * (y1 - y2))
        val ux = ((x1.pow(2) + y1.pow(2)) * (y2 - y3) +
                (x2.pow(2) + y2.pow(2)) * (y3 - y1) +
                (x3.pow(2) + y3.pow(2)) * (y1 - y2)) / d
        val uy = ((x1.pow(2) + y1.pow(2)) * (x3 - x2) +
                (x2.pow(2) + y2.pow(2)) * (x1 - x3) +
                (x3.pow(2) + y3.pow(2)) * (x2 - x1)) / d
        return Point2D.Double(ux, uy)
    }

    private fun calculateIncenter(
        x1: Double, y1: Double,
        x2: Double, y2: Double,
        x3: Double, y3: Double,
        a: Double, b: Double, c: Double
    ): Point2D.Double {
        val perimeter = a + b + c
        val px = (a * x1 + b * x2 + c * x3) / perimeter
        val py = (a * y1 + b * y2 + c * y3) / perimeter
        return Point2D.Double(px, py)
    }

    inner class DrawPanel : JPanel() {
        override fun paintComponent(g: Graphics) {
            super.paintComponent(g)
            val g2 = g as Graphics2D
            val w = width
            val h = height
            val offsetX = w / 2
            val offsetY = h / 2
            val scale = min(w, h) / (2 * gridCount)

            g2.color = Color.LIGHT_GRAY
            for (i in -gridCount..gridCount) {
                val x = offsetX + i * scale
                val y = offsetY - i * scale
                g2.drawLine(x, 0, x, h)
                g2.drawLine(0, y, w, y)
            }

            g2.color = Color.BLACK
            g2.stroke = BasicStroke(2f)
            g2.drawLine(0, offsetY, w, offsetY)
            g2.drawLine(offsetX, 0, offsetX, h)

            if (shouldDraw) {
                val x1Pix = offsetX + (x1 * scale).toInt()
                val y1Pix = offsetY - (y1 * scale).toInt()
                val x2Pix = offsetX + (x2 * scale).toInt()
                val y2Pix = offsetY - (y2 * scale).toInt()
                val x3Pix = offsetX + (x3 * scale).toInt()
                val y3Pix = offsetY - (y3 * scale).toInt()

                g2.color = Color.BLUE
                g2.stroke = BasicStroke(2f)
                g2.drawPolygon(intArrayOf(x1Pix, x2Pix, x3Pix), intArrayOf(y1Pix, y2Pix, y3Pix), 3)

                g2.color = Color.RED
                g2.fillOval(x1Pix - 4, y1Pix - 4, 8, 8)
                g2.fillOval(x2Pix - 4, y2Pix - 4, 8, 8)
                g2.fillOval(x3Pix - 4, y3Pix - 4, 8, 8)

                g2.color = Color.BLACK
                g2.drawString("T1(${trim(x1)},${trim(y1)})", x1Pix + 5, y1Pix - 5)
                g2.drawString("T2(${trim(x2)},${trim(y2)})", x2Pix + 5, y2Pix - 5)
                g2.drawString("T3(${trim(x3)},${trim(y3)})", x3Pix + 5, y3Pix - 5)

                // Opisani krug
                g2.color = Color.GREEN
                val rPix = (r * scale).toInt()
                val circX = (circumCenter.x * scale + offsetX).toInt()
                val circY = (offsetY - circumCenter.y * scale).toInt()
                g2.drawOval(circX - rPix, circY - rPix, 2 * rPix, 2 * rPix)
                g2.fillOval(circX - 3, circY - 3, 6, 6)
                g2.drawString("R(%.2f, %.2f)".format(circumCenter.x, circumCenter.y), circX + rPix + 5, circY)

                // Upisani krug
                g2.color = Color.MAGENTA
                val rInPix = (rIn * scale).toInt()
                val inX = (inCenter.x * scale + offsetX).toInt()
                val inY = (offsetY - inCenter.y * scale).toInt()
                g2.drawOval(inX - rInPix, inY - rInPix, 2 * rInPix, 2 * rInPix)
                g2.fillOval(inX - 3, inY - 3, 6, 6)
                g2.drawString("r(%.2f, %.2f)".format(inCenter.x, inCenter.y), inX + rInPix + 5, inY)
            }
        }

        private fun trim(d: Double): String = "%.2f".format(d)
    }
}

fun main() {
    SwingUtilities.invokeLater {
        TrokutApp().isVisible = true
    }
}
